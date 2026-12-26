import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream


val wispcraft = rootProject.file("target_teavm_javascript/javascript/wispcraft.js")
val letters = ('!'..'~').filter { it !in "<>&\"'\\`" }.take(85).joinToString("")

fun base85(bytes: ByteArray): String {
	val out = StringBuilder(bytes.size / 4 * 5 + 5)
	val five = CharArray(5)
	for (i in bytes.indices step 4) {
		var n = 0L
		for (j in 0 until 4) {
			n = n shl 8 or (if (i + j < bytes.size) bytes[i + j].toLong() and 255 else 0L)
		}
		for (j in 4 downTo 0) {
			five[j] = letters[(n % 85).toInt()]
			n /= 85
		}
		out.append(five)
	}
	return out.toString()
}

fun zip(bytes: ByteArray): ByteArray {
	val out = ByteArrayOutputStream()
	DeflaterOutputStream(out, Deflater(9)).use { it.write(bytes) }
	return out.toByteArray()
}

fun pack(html: String, id: String, end: String, read: (String) -> ByteArray, deflate: Boolean): String {
	val start = "<script type=\"text/plain\" id=\"$id\">"
	val from = html.indexOf(start)
	val to = html.indexOf(end, from)
	if (from < 0 || to < 0) {
		return html
	}
	var bytes = read(html.substring(from + start.length, to).trim())
	if (deflate) {
		bytes = zip(bytes)
	}
	val tag = "<script type=\"text/plain\" id=\"$id\" data-length=\"${bytes.size}\" data-letters=\"$letters\"${if (deflate) " data-deflate" else ""}>"
	return html.substring(0, from) + tag + "\n" + base85(bytes) + html.substring(to)
}

tasks.matching { it.name.startsWith("make") && (it.name.endsWith("OfflineDownload") || it.name.endsWith("WasmClientBundle")) }.configureEach {
	doLast {
		outputs.files.asFileTree.filter { it.name.endsWith("html") && it.name.contains("Offline") }.forEach { file ->
			val before = file.readText()
			var html = pack(before, "launch_code", "\n</script>\n<script type=\"text/plain\" id=\"launch_assets\"", { it.toByteArray() }, true)
			if (html.contains("id=\"launch_assets\">\n\"data:")) {
				html = pack(html, "launch_assets", "\n</script>", { Base64.getDecoder().decode(it.trim('"').substringAfter("base64,")) }, false)
			}
			html = html.replace("id=\"wispcraft\">", "id=\"wispcraft\">\n" + wispcraft.readText())
			file.writeText(html)
			println("${file.name}: ${before.length / 1000000} mb -> ${html.length / 1000000} mb")
		}
	}
}
