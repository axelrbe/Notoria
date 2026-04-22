package com.androidapp.noteapp.integration

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.filters.SmallTest
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.data.room.dao.NoteDao
import com.androidapp.noteapp.data.room.database.NoteDatabase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject
import javax.inject.Named

@HiltAndroidTest
@SmallTest
class NoteDaoTest {

    @get:Rule
    var hiltRule = HiltAndroidRule(this)

    @get:Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Inject
    @Named("test_db")
    lateinit var db: NoteDatabase
    private lateinit var noteDao: NoteDao

    @Before
    fun setup() {
        hiltRule.inject()
        noteDao = db.noteDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndGetNote() = runBlocking {
        val note = createNote(1, "Integration Test", "Testing Room")
        noteDao.insert(note)
        val allNotes = noteDao.getAllNotes("").first()

        Assert.assertEquals(1, allNotes.size)
        Assert.assertEquals("Integration Test", allNotes[0].title)
    }

    @Test
    fun updateNote() = runBlocking {
        val note = createNote(1, "Original Title", "Original Content")
        noteDao.insert(note)

        val updatedNote = note.copy(title = "Updated Title", content = "Updated Content")
        noteDao.update(updatedNote)
        val fetchedNote = noteDao.getNote(1, "").first()

        Assert.assertEquals("Updated Title", fetchedNote?.title)
        Assert.assertEquals("Updated Content", fetchedNote?.content)
    }

    @Test
    fun deleteNote() = runBlocking {
        val note = createNote(1, "To Delete", "Content")
        noteDao.insert(note)

        noteDao.deleteNote(note)
        val allNotes = noteDao.getAllNotes("").first()

        Assert.assertEquals(0, allNotes.size)
    }

    @Test
    fun moveExpiredNotesToTrash() = runBlocking {
        val now = System.currentTimeMillis()
        val expiredNote = createNote(1, "Expired", "Content").copy(expireDate = now - 1000)
        val activeNote = createNote(2, "Active", "Content").copy(expireDate = now + 10000)

        noteDao.insert(expiredNote)
        noteDao.insert(activeNote)

        noteDao.moveExpiredNotesToTrash(now, "")
        val allActiveNotes = noteDao.getAllNotes("").first()
        val trashedNotes = noteDao.getTrashedNotes("").first()

        Assert.assertEquals(1, allActiveNotes.size)
        Assert.assertEquals("Active", allActiveNotes[0].title)
        Assert.assertEquals(1, trashedNotes.size)
        Assert.assertEquals("Expired", trashedNotes[0].title)
    }

    @Test
    fun searchNotes_returnsFilteredResults() = runBlocking {
        noteDao.insert(createNote(1, "Apple", "Fruit"))
        noteDao.insert(createNote(2, "Banana", "Fruit"))
        noteDao.insert(createNote(3, "Carrot", "Vegetable"))

        val searchResult = noteDao.searchNotes("Fruit", "").first()

        Assert.assertEquals(2, searchResult.size)
        Assert.assertTrue(searchResult.any { it.title == "Apple" })
        Assert.assertTrue(searchResult.any { it.title == "Banana" })
    }

    @Test
    fun deleteAllNotes_clearsTable() = runBlocking {
        noteDao.insert(createNote(1, "Note 1", "Content"))
        noteDao.insert(createNote(2, "Note 2", "Content"))

        noteDao.deleteAllNotes("")
        val allNotes = noteDao.getAllNotes("").first()

        Assert.assertEquals(0, allNotes.size)
    }

    private fun createNote(id: Int, title: String, content: String) = Note(
        id = id,
        title = title,
        content = content,
        saveDate = System.currentTimeMillis(),
        lastUpdateDate = System.currentTimeMillis(),
        theme = Theme(emptyList(), "Topic"),
        isFavorite = false,
        isLocked = false,
        password = "",
        expireDate = null
    )
}
