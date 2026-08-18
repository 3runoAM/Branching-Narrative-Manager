package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.paragraph.Choice;
import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import com.brunoam.branching_narrative_manager.paragraph.Type;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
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

    @BeforeEach
    void setUp() {
        Story story = new Story();
        story.setTitle("Test Story");
        story.setPlot("Test Story Plot");
        entityManager.persistAndFlush(story);

        Paragraph paragraph = new Paragraph();
        paragraph.setStory(story);
        paragraph.setParagraphNumber(1);
        paragraph.setDescription("Sample paragraph description");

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
    }

    @Nested
    class FindByTitle {
        @Test
        @DisplayName("Should return a story when it exists")
        void shouldReturnStoryWhenExists() {
            Optional<Story> foundStory = storyRepository.findByTitle("Test Story");

            assertTrue(foundStory.isPresent());
            assertEquals("Test Story", foundStory.get().getTitle());
            assertEquals("Test Story Plot", foundStory.get().getPlot());
            assertEquals(1, foundStory.get().getParagraphs().size());
        }

        @Test
        @DisplayName("Should return empty optional when story does not exist")
        void shouldReturnEmptyOptionalWhenStoryDoesNotExist() {
            Optional<Story> foundStory = storyRepository.findByTitle("Other story");
            assertTrue(foundStory.isEmpty());
        }
    }

    @Nested
    class countParagraphsFromStoryById {
        @Test
        @DisplayName("Should return the correct count of paragraphs for a given story")
        void shouldReturnCorrectCountOfParagraphs() {
            Story story = storyRepository.findByTitle("Test Story").orElseThrow();

            Long paragraphCount = storyRepository.countParagraphsFromStoryById(story.getId());

            assertEquals(1L, paragraphCount);
        }
    }

    @Nested
    class countOrphanChoicesByStoryId {
        @Test
        @DisplayName("Should return the correct count of orphan choices for a given story")
        void shouldReturnCorrectCountOfOrphanChoices() {
            Story story = storyRepository.findByTitle("Test Story").orElseThrow();

            Long orphanChoiceCount = storyRepository.countOrphanChoicesByStoryId(story.getId());

            assertEquals(2L, orphanChoiceCount);
        }
    }

    @Nested
    class getByIdAndTitle {
        @Test
        @DisplayName("Should return a story when it exists with the given id and title")
        void shouldReturnStoryWhenExistsWithGivenIdAndTitle() {
            Story story = storyRepository.findByTitle("Test Story").orElseThrow();

            Optional<Story> foundStory = storyRepository.getByIdAndTitle(story.getId(), "Test Story");

            assertTrue(foundStory.isPresent());
            assertEquals("Test Story", foundStory.get().getTitle());
            assertEquals("Test Story Plot", foundStory.get().getPlot());
        }

        @Test
        @DisplayName("Should return empty optional when story does not exist with the given id and title")
        void shouldReturnEmptyOptionalWhenStoryDoesNotExistWithGivenIdAndTitle() {
            Optional<Story> foundStory = storyRepository.getByIdAndTitle(java.util.UUID.randomUUID(), "Other story");
            assertTrue(foundStory.isEmpty());
        }
    }
}
