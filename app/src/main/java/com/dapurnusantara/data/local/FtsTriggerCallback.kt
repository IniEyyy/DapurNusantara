package com.dapurnusantara.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class FtsTriggerCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS recipes_ai AFTER INSERT ON recipes BEGIN
              INSERT INTO recipes_fts(rowid, nama, kategori, bahan_text)
              VALUES (new.rowid, new.nama, new.kategori, new.bahan_text);
            END
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS recipes_ad AFTER DELETE ON recipes BEGIN
              INSERT INTO recipes_fts(recipes_fts, rowid, nama, kategori, bahan_text)
              VALUES ('delete', old.rowid, old.nama, old.kategori, old.bahan_text);
            END
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS recipes_au AFTER UPDATE ON recipes BEGIN
              INSERT INTO recipes_fts(recipes_fts, rowid, nama, kategori, bahan_text)
              VALUES ('delete', old.rowid, old.nama, old.kategori, old.bahan_text);
              INSERT INTO recipes_fts(rowid, nama, kategori, bahan_text)
              VALUES (new.rowid, new.nama, new.kategori, new.bahan_text);
            END
            """.trimIndent()
        )
    }
}
