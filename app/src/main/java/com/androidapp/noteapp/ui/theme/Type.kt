package com.androidapp.noteapp.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.androidapp.noteapp.R

val audioWideFamily = FontFamily(Font(R.font.audiowide))
val limelightFamily = FontFamily(Font(R.font.limelight))
val storyScriptFamily = FontFamily(Font(R.font.storyscript))
val lavishlyYoursFamily = FontFamily(Font(R.font.lavishlyyours))
val imperialScriptFamily = FontFamily(Font(R.font.imperialscript))
val unifrakturMaguntiaFamily = FontFamily(Font(R.font.unifrakturmaguntia))
val quanticoFamily = FontFamily(Font(R.font.quantico_regular))
val asimovianFamily = FontFamily(Font(R.font.asimovian))
val antaFamily = FontFamily(Font(R.font.anta))

enum class NoteFont {
    SYSTEM,
    SANS,
    SERIF,
    MONO,
    HANDWRITING,
    AUDIOWIDE,
    LIMELIGHT,
    STORYSCRIPT,
    LAVISHLYYOURS,
    IMPERIALSCRIPT,
    UNIFRAKTURMAGUNTIA,
    ANTA,
    ASIMOVIAN,
    QUANTICO
}

fun NoteFont.toFontFamily(): FontFamily = when (this) {
    NoteFont.SYSTEM -> FontFamily.Default
    NoteFont.SANS -> FontFamily.SansSerif
    NoteFont.SERIF -> FontFamily.Serif
    NoteFont.MONO -> FontFamily.Monospace
    NoteFont.HANDWRITING -> FontFamily.Cursive
    NoteFont.AUDIOWIDE -> audioWideFamily
    NoteFont.LIMELIGHT -> limelightFamily
    NoteFont.STORYSCRIPT -> storyScriptFamily
    NoteFont.LAVISHLYYOURS -> lavishlyYoursFamily
    NoteFont.IMPERIALSCRIPT -> imperialScriptFamily
    NoteFont.UNIFRAKTURMAGUNTIA -> unifrakturMaguntiaFamily
    NoteFont.ANTA -> antaFamily
    NoteFont.ASIMOVIAN -> asimovianFamily
    NoteFont.QUANTICO -> quanticoFamily
}