package com.example.notecode.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.notecode.dao.CardTagDao;
import com.example.notecode.dao.KnowledgeCardDao;
import com.example.notecode.dao.TagDao;
import com.example.notecode.model.CardTagCrossRef;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;


@Database(
        entities = {
                KnowledgeCard.class,
                Tag.class,
                CardTagCrossRef.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract KnowledgeCardDao knowledgeCardDao();
    public abstract TagDao tagDao();
    public abstract CardTagDao cardTagDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "codenote_database"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
