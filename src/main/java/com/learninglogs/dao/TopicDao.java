package com.learninglogs.dao;

import com.learninglogs.entity.Topic;
import java.util.ArrayList;

public interface TopicDao {
    boolean insertTopic(Topic topic);
    ArrayList<Topic> fetchAllTopics();
    Topic findTopicByName(String name);

    Topic findTopicById(int id);
    boolean updateTopic(Topic topic);
    boolean deleteTopic(int id);
    ArrayList<Topic> searchTopics(String keyword);

    ArrayList<Topic> fetchAllTopicsByUserId(int userId);
    ArrayList<Topic> searchTopicsByUserId(int userId, String keyword);

    boolean checkUserForTopic(int userId, int topicId);
}
