package com.example.quran.domain.model

/** One recording by a reciter, who may have several: murattal, mujawwad, or another riwaya. */
data class Recitation(
    val id: Int,
    val reciter: String,
    val englishReciter: String,
    val style: String,
    val englishStyle: String,
    val surahs: Set<Int>,
    private val server: String,
) {
    fun audioUrl(surah: Int): String = server + surah.toString().padStart(3, '0') + ".mp3"
}

data class AyahTiming(val ayah: Int, val startMs: Long, val endMs: Long)

/** Null before the first ayah, during the basmala for example. */
fun List<AyahTiming>.at(positionMs: Long): AyahTiming? = lastOrNull { it.startMs <= positionMs }
