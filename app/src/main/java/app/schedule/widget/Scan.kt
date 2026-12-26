package app.schedule.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

// Распознавание расписания по фото через Claude API.
object Scan {
    // Если модель недоступна для твоего ключа, поменяй название здесь.
    private const val MODEL = "claude-sonnet-5-5"

    private const val PROMPT = "This is a photo or screenshot of a school timetable. " +
        "Extract every lesson and every break. Reply with JSON only, no other text, in exactly this format: " +
        "{\"days\":{\"2\":[{\"t\":\"l\",\"s\":480,\"e\":540,\"n\":\"Subject\",\"m\":\"➗\"},{\"t\":\"b\",\"s\":660,\"e\":690}]}} " +
        "Keys of days: 2=Monday, 3=Tuesday, 4=Wednesday, 5=Thursday, 6=Friday, 7=Saturday, 1=Sunday; include only days that appear in the timetable. " +
        "t is \"l\" for a lesson and \"b\" for a break (recess, lunch). " +
        "s and e are the start and end times in minutes after midnight (08:00 = 480, 11:30 = 690). Use the times written in the timetable. " +
        "If the timetable shows no times, assume lessons of 60 minutes starting at 08:00 with a 30 minute break after the third lesson. " +
        "n is the subject name exactly as written in the image, in its original language; breaks have no n and no m. m is a single emoji that best represents the subject (for example ➗ for mathematics, 🇬🇧 for English). " +
        "Skip empty cells. Sort each day by start time."

    private fun jpeg(c: Context, uri: Uri): String {
        val o = BitmapFactory.Options()
        o.inJustDecodeBounds = true
        c.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
        var ss = 1
        while (Math.max(o.outWidth, o.outHeight) / ss > 3000) ss *= 2
        val o2 = BitmapFactory.Options()
        o2.inSampleSize = ss
        var bmp: Bitmap = c.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o2) }
            ?: throw Exception("cannot read image")
        var rot = 0
        try {
            c.contentResolver.openInputStream(uri)?.use {
                val ex = ExifInterface(it)
                rot = when (ex.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            }
        } catch (e: Exception) {
        }
        val mx = Math.max(bmp.width, bmp.height)
        val k = if (mx > 1600) 1600f / mx else 1f
        if (rot != 0 || k < 1f) {
            val mt = Matrix()
            mt.postRotate(rot.toFloat())
            mt.postScale(k, k)
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, mt, true)
        }
        val bo = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, bo)
        return Base64.encodeToString(bo.toByteArray(), Base64.NO_WRAP)
    }

    // prov: 0 = Claude, 1 = Gemini
    fun recognize(c: Context, uri: Uri, prov: Int, key: String): MutableMap<Int, MutableList<Item>> {
        val b64 = jpeg(c, uri)
        val out = if (prov == 1) gemini(b64, key) else claude(b64, key)
        return parse(out)
    }

    private const val GBASE = "https://generativelanguage.googleapis.com/v1beta/models"

    private fun errText(resp: String): String = try {
        JSONObject(resp).getJSONObject("error").getString("message")
    } catch (e: Exception) {
        resp.take(200)
    }

    private fun gcall(model: String, b64: String, key: String): Pair<Int, String> {
        val p1 = JSONObject().put(
            "inline_data", JSONObject().put("mime_type", "image/jpeg").put("data", b64)
        )
        val p2 = JSONObject().put("text", PROMPT)
        val body = JSONObject()
            .put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(p1).put(p2))))
            .put("generationConfig", JSONObject().put("responseMimeType", "application/json").put("temperature", 0))
        try {
            val con = URL("$GBASE/$model:generateContent").openConnection() as HttpURLConnection
            con.requestMethod = "POST"
            con.connectTimeout = 15000
            con.readTimeout = 40000
            con.doOutput = true
            con.setRequestProperty("content-type", "application/json")
            con.setRequestProperty("x-goog-api-key", key)
            con.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = con.responseCode
            val st = if (code in 200..299) con.inputStream else con.errorStream
            val resp = st?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            con.disconnect()
            return Pair(code, resp)
        } catch (e: java.io.IOException) {
            return Pair(408, "timeout / network: " + (e.message ?: ""))
        }
    }

    // Список доступных быстрых моделей Gemini (на случай, если название поменялось)
    private fun gmodels(key: String): List<String> {
        val con = URL("$GBASE?pageSize=200").openConnection() as HttpURLConnection
        con.connectTimeout = 20000
        con.readTimeout = 30000
        con.setRequestProperty("x-goog-api-key", key)
        val code = con.responseCode
        val st = if (code in 200..299) con.inputStream else con.errorStream
        val resp = st?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        con.disconnect()
        if (code !in 200..299) return emptyList()
        val arr = JSONObject(resp).optJSONArray("models") ?: return emptyList()
        val out = mutableListOf<String>()
        val bad = listOf("lite", "image", "tts", "audio", "live", "embedding", "thinking")
        for (i in 0 until arr.length()) {
            val m = arr.getJSONObject(i)
            val name = m.optString("name").removePrefix("models/")
            val methods = m.optJSONArray("supportedGenerationMethods")
            var ok = false
            if (methods != null) {
                for (j in 0 until methods.length()) if (methods.optString(j) == "generateContent") ok = true
            }
            if (ok && name.startsWith("gemini") && name.contains("flash") && bad.none { name.contains(it) }) out.add(name)
        }
        val stable = out.filter { !it.contains("preview") && !it.contains("exp") }
        return stable.sortedDescending() + out.filter { it !in stable }.sortedDescending()
    }

    private fun gemini(b64: String, key: String): String {
        // При перегрузке, лимите или таймауте пробуем другие модели
        val names = mutableListOf("gemini-flash-latest", "gemini-flash-lite-latest")
        var extra = false
        var r = Pair(0, "")
        var i = 0
        while (i < names.size) {
            var n = 0
            while (true) {
                r = gcall(names[i], b64, key)
                if (r.first in 200..299) break
                if ((r.first == 503 || r.first == 500) && n < 1) {
                    n++
                    Thread.sleep(2000)
                    continue
                }
                break
            }
            if (r.first in 200..299) break
            if (!extra && r.first in listOf(404, 408, 429, 500, 503)) {
                extra = true
                names.addAll(gmodels(key).filter { it !in names }.take(2))
            }
            i++
        }
        if (r.first == 408) throw Exception(r.second)
        if (r.first !in 200..299) throw Exception("HTTP ${r.first}: ${errText(r.second)}")
        try {
            val parts = JSONObject(r.second).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            return sb.toString()
        } catch (e: Exception) {
            throw Exception("empty answer from Gemini")
        }
    }

    private fun claude(b64: String, key: String): String {
        val img = JSONObject().put("type", "image").put(
            "source", JSONObject().put("type", "base64").put("media_type", "image/jpeg").put("data", b64)
        )
        val txt = JSONObject().put("type", "text").put("text", PROMPT)
        val body = JSONObject()
            .put("model", MODEL)
            .put("max_tokens", 4000)
            .put(
                "messages",
                JSONArray().put(JSONObject().put("role", "user").put("content", JSONArray().put(img).put(txt)))
            )

        val con = URL("https://api.anthropic.com/v1/messages").openConnection() as HttpURLConnection
        con.requestMethod = "POST"
        con.connectTimeout = 20000
        con.readTimeout = 120000
        con.doOutput = true
        con.setRequestProperty("content-type", "application/json")
        con.setRequestProperty("x-api-key", key)
        con.setRequestProperty("anthropic-version", "2023-06-01")
        con.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

        val code = con.responseCode
        val st = if (code in 200..299) con.inputStream else con.errorStream
        val resp = st?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
        con.disconnect()
        if (code !in 200..299) {
            val msg = try {
                JSONObject(resp).getJSONObject("error").getString("message")
            } catch (e: Exception) {
                resp.take(200)
            }
            throw Exception("HTTP $code: $msg")
        }

        val blocks = JSONObject(resp).getJSONArray("content")
        val sb = StringBuilder()
        for (i in 0 until blocks.length()) {
            val b = blocks.getJSONObject(i)
            if (b.optString("type") == "text") sb.append(b.optString("text"))
        }
        return sb.toString()
    }

    private fun parse(out: String): MutableMap<Int, MutableList<Item>> {
        val a = out.indexOf('{')
        val z = out.lastIndexOf('}')
        if (a < 0 || z <= a) throw Exception("no JSON in answer")
        val days = JSONObject(out.substring(a, z + 1)).getJSONObject("days")

        val res = mutableMapOf<Int, MutableList<Item>>()
        for (k in days.keys()) {
            val d = k.toIntOrNull() ?: continue
            if (d !in 1..7) continue
            val arr = days.getJSONArray(k)
            val l = mutableListOf<Item>()
            for (j in 0 until arr.length()) {
                val x = arr.getJSONObject(j)
                val t = if (x.optString("t") == "b") "b" else "l"
                val s = x.optInt("s", -1)
                val e = x.optInt("e", -1)
                if (s < 0 || e <= s || e > 1440) continue
                val n = if (t == "l" && !x.isNull("n")) x.optString("n").trim() else ""
                val m = if (t == "l" && !x.isNull("m")) x.optString("m").trim().take(8) else ""
                l.add(Item(t, s, e, n, "", m))
            }
            l.sortBy { it.s }
            if (l.isNotEmpty()) res[d] = l
        }
        if (res.values.none { list -> list.any { it.t == "l" } }) throw Exception("no lessons found")
        return res
    }
}
