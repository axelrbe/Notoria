package com.androidapp.noteapp.data.room.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.androidapp.noteapp.data.models.*
import com.androidapp.noteapp.data.room.dao.*
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Database(entities = [Note::class, Game::class, NoteHistory::class], version = 1, exportSchema = false)
@TypeConverters(
    ThemeConverter::class,
    NoteFontConverter::class,
    StringListConverter::class,
    NoteEffectConverter::class,
    VoiceMemoConverter::class
)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun gameDao(): GameDao
    abstract fun noteHistoryDao(): NoteHistoryDao
}

class VoiceMemoConverter {
    private val gson = Gson()
    @TypeConverter fun fromVoiceMemoList(v: List<VoiceMemo>): String = gson.toJson(v)
    @TypeConverter fun toVoiceMemoList(v: String): List<VoiceMemo> = try {
        gson.fromJson(v, object : TypeToken<List<VoiceMemo>>() {}.type) ?: emptyList()
    } catch (e: Exception) { emptyList() }
}

class ThemeConverter {
    private val gson = Gson()
    @TypeConverter fun fromTheme(t: Theme): String = gson.toJson(t)
    @TypeConverter fun toTheme(v: String): Theme = try {
        if (v.toLongOrNull() != null) Theme.DEFAULT else gson.fromJson(v, Theme::class.java) ?: Theme.DEFAULT
    } catch (e: Exception) { Theme.DEFAULT }
}

class NoteFontConverter {
    @TypeConverter fun fromFont(f: NoteFont): String = f.name
    @TypeConverter fun toFont(v: String): NoteFont = runCatching { NoteFont.valueOf(v) }.getOrDefault(NoteFont.SYSTEM)
}

class StringListConverter {
    private val gson = Gson()
    @TypeConverter fun fromList(l: List<String>): String = gson.toJson(l)
    @TypeConverter fun toList(v: String): List<String> = try {
        gson.fromJson(v, object : TypeToken<List<String>>() {}.type) ?: emptyList()
    } catch (e: Exception) { emptyList() }
}

class NoteEffectConverter {
    @TypeConverter fun fromEffect(e: NoteEffect): String = e.name
    @TypeConverter fun toEffect(v: String): NoteEffect = runCatching { NoteEffect.valueOf(v) }.getOrDefault(NoteEffect.NONE)
}
