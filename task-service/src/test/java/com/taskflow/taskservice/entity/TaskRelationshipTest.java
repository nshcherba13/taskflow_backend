package com.taskflow.taskservice.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskRelationshipTest {

    @Test
    void addCommentShouldSyncBothSidesOfRelationship() {
        Task task = new Task("Write docs", "Document task API", 1L);
        Comment comment = new Comment("Looks good", task);
        comment.setTask(null);

        task.addComment(comment);

        assertEquals(1, task.getComments().size());
        assertTrue(task.getComments().contains(comment));
        assertSame(task, comment.getTask());
    }

    @Test
    void removeCommentShouldSyncBothSidesOfRelationship() {
        Task task = new Task("Write docs", "Document task API", 1L);
        Comment comment = new Comment("Looks good", task);
        task.addComment(comment);

        task.removeComment(comment);

        assertTrue(task.getComments().isEmpty());
        assertNull(comment.getTask());
    }

    @Test
    void addTagShouldSyncBothSidesOfRelationship() {
        Task task = new Task("Write docs", "Document task API", 1L);
        Tag tag = new Tag("backend");

        task.addTag(tag);

        assertEquals(1, task.getTags().size());
        assertTrue(task.getTags().contains(tag));
        assertTrue(tag.getTasks().contains(task));
    }

    @Test
    void removeTagShouldSyncBothSidesOfRelationship() {
        Task task = new Task("Write docs", "Document task API", 1L);
        Tag tag = new Tag("backend");
        task.addTag(tag);

        task.removeTag(tag);

        assertTrue(task.getTags().isEmpty());
        assertTrue(tag.getTasks().isEmpty());
    }
}
