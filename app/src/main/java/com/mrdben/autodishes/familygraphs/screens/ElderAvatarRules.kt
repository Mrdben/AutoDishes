package com.mrdben.autodishes.familygraphs.screens

import androidx.compose.ui.graphics.Color
import com.mrdben.autodishes.familygraphs.data.Gender
import java.security.MessageDigest

private val maleAvatarColors = listOf(
    Color(0xFF24757C), Color(0xFF2B6F97), Color(0xFF317A69), Color(0xFF3D6FAD),
    Color(0xFF267D70), Color(0xFF456D9C), Color(0xFF4A7962), Color(0xFF23719A)
)

private val femaleAvatarColors = listOf(
    Color(0xFFB04D5A), Color(0xFFA94F83), Color(0xFFB35430), Color(0xFFA4516B),
    Color(0xFF9E5F17), Color(0xFFB04747), Color(0xFF9C578F), Color(0xFFA85735)
)

/** Same elder ID and gender always produce the same color, across devices and list orders. */
fun elderAvatarBackgroundColor(elderId: String, gender: Gender): Color {
    if (gender == Gender.UNKNOWN) return Color(0xFF5F6B73)
    val digest = MessageDigest.getInstance("SHA-256")
        .digest("elder-avatar-v1:$elderId".toByteArray(Charsets.UTF_8))
    val index = (digest[0].toInt() and 0xFF) % 8
    return if (gender == Gender.MALE) maleAvatarColors[index] else femaleAvatarColors[index]
}
