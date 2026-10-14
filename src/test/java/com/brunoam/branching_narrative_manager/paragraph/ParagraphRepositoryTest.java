package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ParagraphRepositoryTest {

    @Autowired
    private ParagraphRepository paragraphRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    @BeforeEach
    void setUp() {
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);

        Story story = new Story();
        story.setTitle("Sample Story Title");
        story.setPlot("Sample story plot");
        story.setUsers(user);
        entityManager.persistAndFlush(story);

        Paragraph paragraph = new Paragraph();
        paragraph.setStory(story);
        paragraph.setParagraphNumber(1);
        paragraph.setDescription("Sample paragraph description");
        paragraph.setUsers(user);

        Choice choice1 = new Choice();
        choice1.setParagraph(paragraph);
        choice1.setDestinationNumber(2);
        choice1.setDescription("Choice 1 description");
        choice1.setRequirements(List.of());
        choice1.setItemChoices(List.of());

        Choice choice2 = new Choice();
        choice2.setParagraph(paragraph);
        choice2.setDestinationNumber(3);
        choice2.setDescription("Choice 2 description");
        choice2.setRequirements(List.of());
        choice2.setItemChoices(List.of());

        paragraph.setChoices(List.of(choice1, choice2));
        paragraph.setType(Type.STORY);

        entityManager.persistAndFlush(paragraph);
    }

    @Nested
    class findByParagraphNumberAndStoryId {
        @Test
        @DisplayName("Should return a paragraph when it exists for the given paragraph number and story ID")
        void shouldReturnParagraphWhenExists() {
            Story story = entityManager.getEntityManager().createQuery("SELECT s FROM Story s WHERE s.title = :title", Story.class)
                    .setParameter("title", "Sample Story Title")
                    .getSingleResult();

            var result = paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(1, story.getId(), story.getUsers().getId());

            assertTrue(result.isPresent());
            assertEquals("Sample paragraph description", result.get().getDescription());
        }

        @Test
        @DisplayName("Should return empty when no paragraph exists for the given paragraph number and story ID")
        void shouldReturnEmptyWhenNotExists() {
            Story story = entityManager.getEntityManager().createQuery("SELECT s FROM Story s WHERE s.title = :title", Story.class)
                    .setParameter("title", "Sample Story Title")
                    .getSingleResult();

            var result = paragraphRepository.findByParagraphNumberAndStoryIdAndUsersId(99, story.getId(), story.getUsers().getId());

            assertFalse(result.isPresent());
        }
    }

}
