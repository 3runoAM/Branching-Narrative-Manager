package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
        Story story = new Story();
        story.setTitle("Sample Story Title");
        story.setPlot("Sample story plot");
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

        entityManager.persistAndFlush(paragraph);
    }

    @Nested
    class ExistsByParagraphNumber {
        @Test
        @DisplayName("Should return true when paragraph number exists")
        void shouldReturnTrueWhenParagraphNumberExists() {
            assertTrue(paragraphRepository.existsByParagraphNumber(1));
        }

        @Test
        @DisplayName("Should return false when paragraph number does not exist")
        void shouldReturnFalseWhenParagraphNumberDoesNotExist() {
            assertFalse(paragraphRepository.existsByParagraphNumber(999));
        }
    }

}
