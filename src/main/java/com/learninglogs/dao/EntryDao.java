package com.learninglogs.dao;

import com.learninglogs.entity.Entry;
import java.util.ArrayList;

public interface EntryDao {
    boolean insertEntry(Entry entry);
    ArrayList<Entry> fetchAllEntries();
    ArrayList<Entry> fetchEntriesByTopicId(int topicId);

    Entry findEntryById(int id);
    boolean updateEntry(Entry entry);
    boolean deleteEntry(int id);
    ArrayList<Entry> searchEntries(int topicId, String keyword);
}
