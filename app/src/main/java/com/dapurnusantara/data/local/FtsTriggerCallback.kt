package com.dapurnusantara.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class FtsTriggerCallback : RoomDatabase.Callback() {

    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("DROP TRIGGER IF EXISTS recipes_ai")
        db.execSQL("DROP TRIGGER IF EXISTS recipes_ad")
        db.execSQL("DROP TRIGGER IF EXISTS recipes_au")
        db.execSQL(
            """
            CREATE TRIGGER recipes_ai AFTER INSERT ON recipes BEGIN
              INSERT INTO recipes_fts(rowid, nama, kategori, bahan_text)
              VALUES (new.rowid, new.nama, new.kategori, new.bahan_text);
            END
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TRIGGER recipes_ad AFTER DELETE ON recipes BEGIN
              DELETE FROM recipes_fts WHERE rowid = old.rowid;
            END
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TRIGGER recipes_au AFTER UPDATE ON recipes BEGIN
              DELETE FROM recipes_fts WHERE rowid = old.rowid;
              INSERT INTO recipes_fts(rowid, nama, kategori, bahan_text)
              VALUES (new.rowid, new.nama, new.kategori, new.bahan_text);
            END
            """.trimIndent()
        )
    }
}
