package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.paragraph.Choice;
import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class StoryRepositoryTest {

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

//    @BeforeEach
//    void setUp() {
//        Story story = new Story();
//        story.setTitle("Test Story");
//        story.setPlot("Test Story Plot");
//        entityManager.persistAndFlush(story);
//
//        Paragraph paragraph = new Paragraph();
//        paragraph.setStory(story);
//        paragraph.setParagraphNumber(1);
//        paragraph.setDescription("Sample paragraph description");
//
//        Choice choice1 = new Choice();
//        choice1.setParagraph(paragraph);
//        choice1.setDestinationNumber(2);
//        choice1.setDescription("Choice 1 description");
//        choice1.setRequirements(List.of());
//
//        Choice choice2 = new Choice();
//        choice2.setParagraph(paragraph);
//        choice2.setDestinationNumber(3);
//        choice2.setDescription("Choice 2 description");
//        choice2.setRequirements(List.of());
//
//        paragraph.setChoices(List.of(choice1, choice2));
//        paragraph.setType(Type.STORY);
//
//        story.setParagraphs(List.of(paragraph));
//
//        entityManager.persistAndFlush(paragraph);
//    }

    private UUID buildDataBase() {
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);
        var userId = user.getId();

        Story story = new Story();
        story.setTitle("Test Story");
        story.setPlot("Test Story Plot");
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

        Choice choice2 = new Choice();
        choice2.setParagraph(paragraph);
        choice2.setDestinationNumber(3);
        choice2.setDescription("Choice 2 description");
        choice2.setRequirements(List.of());

        paragraph.setChoices(List.of(choice1, choice2));
        paragraph.setType(Type.STORY);

        story.setParagraphs(List.of(paragraph));

        entityManager.persistAndFlush(paragraph);

        return userId;
    }


    @Nested
    class findByTitleAndUsersId {
        @Test
        @DisplayName("Should return a story when it exists")
        void shouldReturnStoryWhenExists() {
            UUID userId = buildDataBase();

            Optional<Story> foundStory = storyRepository.findByTitleAndUsersId("Test Story", userId);

            assertTrue(foundStory.isPresent());
            assertEquals("Test Story", foundStory.get().getTitle());
            assertEquals("Test Story Plot", foundStory.get().getPlot());
            assertEquals(1, foundStory.get().getParagraphs().size());
        }

        @Test
        @DisplayName("Should return empty optional when story does not exist")
        void shouldReturnEmptyOptionalWhenStoryDoesNotExist() {
            UUID userId = buildDataBase();

            Optional<Story> foundStory = storyRepository.findByTitleAndUsersId("Missing Story", userId);

            assertTrue(foundStory.isEmpty());
        }
    }

    @Nested
    class countParagraphsFromStoryById {
        @Test
        @DisplayName("Should return the correct count of paragraphs for a given story")
        void shouldReturnCorrectCountOfParagraphs() {
            UUID userId = buildDataBase();

            Story story = storyRepository.findByTitleAndUsersId("Test Story", userId).orElseThrow();

            Long paragraphCount = storyRepository.countParagraphsFromStoryByIdAndUsersId(story.getId(), userId);

            assertEquals(1L, paragraphCount);
        }
    }

    @Nested
    class countOrphanChoicesByStoryId {
        @Test
        @DisplayName("Should return the correct count of orphan choices for a given story")
        void shouldReturnCorrectCountOfOrphanChoices() {
            UUID userId = buildDataBase();
            Story story = storyRepository.findByTitleAndUsersId("Test Story", userId).orElseThrow();

            Long orphanChoiceCount = storyRepository.countOrphanChoicesByStoryIdAndUsersId(story.getId(), userId);

            assertEquals(2L, orphanChoiceCount);
        }
    }

    @Nested
    class getByIdAndTitleAndUsersId {
        @Test
        @DisplayName("Should return a story when it exists with the given id and title")
        void shouldReturnStoryWhenExistsWithGivenIdAndTitle() {
            UUID userId = buildDataBase();
            Story story = storyRepository.findByTitleAndUsersId("Test Story", userId).orElseThrow();

            Optional<Story> foundStory = storyRepository.getByIdAndTitleAndUsersId(story.getId(), "Test Story", userId);

            assertTrue(foundStory.isPresent());
            assertEquals("Test Story", foundStory.get().getTitle());
            assertEquals("Test Story Plot", foundStory.get().getPlot());
        }

        @Test
        @DisplayName("Should return empty optional when story does not exist with the given id and title")
        void shouldReturnEmptyOptionalWhenStoryDoesNotExistWithGivenIdAndTitle() {
            UUID userId = buildDataBase();
            Optional<Story> foundStory = storyRepository.getByIdAndTitleAndUsersId(java.util.UUID.randomUUID(), "Other story", userId);
            assertTrue(foundStory.isEmpty());
        }
    }
}
