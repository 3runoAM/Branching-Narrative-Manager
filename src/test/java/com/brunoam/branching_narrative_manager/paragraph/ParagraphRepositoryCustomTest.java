package com.brunoam.branching_narrative_manager.paragraph;

import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.shared.util.RepositoryUtils;
import com.brunoam.branching_narrative_manager.story.Story;
import com.brunoam.branching_narrative_manager.user.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@DataJpaTest
public class ParagraphRepositoryCustomTest {

    @Autowired
    private ParagraphRepositoryCustom paragraphRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private RepositoryUtils repositoryUtils;

    private List<UUID> buildDataBase(){
        Users user = new Users();
        user.setEmail("user@email.com");
        user.setPassword("password123456");
        entityManager.persistAndFlush(user);
        var userId = user.getId();

        Story storyA = new Story();
        storyA.setTitle("Test Story A");
        storyA.setPlot("Test Story Plot B");
        storyA.setUsers(user);
        entityManager.persistAndFlush(storyA);
        var idStoryA = storyA.getId();

        Paragraph paragraph1A = new Paragraph();
        paragraph1A.setStory(storyA);
        paragraph1A.setParagraphNumber(1);
        paragraph1A.setDescription("Sample paragraph description for Story A");
        paragraph1A.setUsers(user);
        Choice choice1 = new Choice();
        choice1.setParagraph(paragraph1A);
        choice1.setDestinationNumber(2);
        choice1.setDescription("Choice 1 description for paragraph 1 of Story A");
        choice1.setRequirements(List.of());
        choice1.setItemChoices(List.of());
        Choice choice2 = new Choice();
        choice2.setParagraph(paragraph1A);
        choice2.setDestinationNumber(3);
        choice2.setDescription("Choice 2 description for paragraph 1 of Story A");
        choice2.setRequirements(List.of());
        choice2.setItemChoices(List.of());
        paragraph1A.setChoices(List.of(choice1, choice2));
        paragraph1A.setType(Type.STORY);
        storyA.setParagraphs(List.of(paragraph1A));

        entityManager.persistAndFlush(paragraph1A);

        Story storyB = new Story();
        storyB.setTitle("Test Story B");
        storyB.setPlot("Test Story Plot B");
        storyB.setUsers(user);
        entityManager.persistAndFlush(storyB);
        var IdStoryB = storyB.getId();

        Paragraph paragraph1B = new Paragraph();
        paragraph1B.setStory(storyB);
        paragraph1B.setParagraphNumber(1);
        paragraph1B.setDescription("Sample paragraph description for Story B");
        paragraph1B.setUsers(user);
        Choice choice1B = new Choice();
        choice1B.setParagraph(paragraph1B);
        choice1B.setDestinationNumber(2);
        choice1B.setDescription("Choice 1 description for paragraph 1 of Story B");
        choice1B.setRequirements(List.of());
        choice1B.setItemChoices(List.of());
        Choice choice2B = new Choice();
        choice2B.setParagraph(paragraph1B);
        choice2B.setDestinationNumber(3);
        choice2B.setDescription("Choice 2 description for paragraph 1 of Story B");
        choice2B.setRequirements(List.of());
        choice2B.setItemChoices(List.of());
        paragraph1B.setChoices(List.of(choice1B, choice2B));
        paragraph1B.setType(Type.STORY);

        storyB.setParagraphs(List.of(paragraph1B));

        entityManager.persistAndFlush(paragraph1B);


        return List.of(idStoryA, IdStoryB, userId);
    }

    @Nested
    class searchParagraphsByStory {
        @Test
        @DisplayName("Should return a pageable result of MinimalParagraphDTO when searching paragraphs by an existent story id")
        void shouldReturnPageableResultOfMinimalParagraphDTOWhenSearchingParagraphsByExistentStoryId() {
            var storyIdsList = buildDataBase();
            var storyId = storyIdsList.get(0);
            var userId = storyIdsList.get(2);

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<MinimalParagraphDTO>> result = paragraphRepository.searchParagraphsByStory(storyId, "", 1, 10, userId);

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().get(0).paragraphNumber());
            assertEquals(Type.valueOf("STORY"), result.data().get(0).type());
            assertFalse(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should return an empty pageable result when searching paragraphs by a non-existent story id")
        void shouldReturnEmptyPageableResultWhenSearchingParagraphsByNonExistentStoryId() {
            var nonExistentStoryId = UUID.randomUUID();
            var userId = UUID.randomUUID();

            PageableResultDTO<List<MinimalParagraphDTO>> result = paragraphRepository.searchParagraphsByStory(nonExistentStoryId, "", 1, 10, userId);

            assertEquals(0, result.elementCount());
            assertTrue(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should filter paragraphs by description search term")
        void shouldFilterParagraphsBySearchTerm() {
            var storyIdsList = buildDataBase();
            var storyId = storyIdsList.get(0);
            var userId = storyIdsList.get(2);

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);
            when(repositoryUtils.formarLike("story a")).thenReturn("%story a%");

            PageableResultDTO<List<MinimalParagraphDTO>> result =
                    paragraphRepository.searchParagraphsByStory(
                            storyId,
                            "Story A",
                            1,
                            10,
                            userId
                    );

            assertEquals(1, result.elementCount());
            assertEquals(1, result.data().size());
            assertEquals(1, result.data().get(0).paragraphNumber());
        }



    }

    @Nested
    class searchOrphanChoicesByStory {
        @Test
        @DisplayName("Should return a pageable result of orphan choices when searching by an existent story id")
        void shouldReturnPageableResultOfOrphanChoicesWhenSearchingByExistentStoryId() {
            var storyIdsList = buildDataBase();
            var storyId = storyIdsList.get(0);
            var userId = storyIdsList.get(2);

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<Integer>> result = paragraphRepository.searchOrphanChoicesByStory(storyId, 0, 1, 10, userId);

            assertEquals(2, result.elementCount());
            assertTrue(result.data().contains(2));
            assertTrue(result.data().contains(3));
        }

        @Test
        @DisplayName("Should return an empty pageable result when searching orphan choices by a non-existent story id")
        void shouldReturnEmptyPageableResultWhenSearchingOrphanChoicesByNonExistentStoryId() {
            var nonExistentStoryId = UUID.randomUUID();
            var userId = UUID.randomUUID();

            PageableResultDTO<List<Integer>> result = paragraphRepository.searchOrphanChoicesByStory(nonExistentStoryId, 0,1, 10, userId);

            assertEquals(0, result.elementCount());
            assertTrue(result.data().isEmpty());
        }

        @Test
        @DisplayName("Should filter orphan choices by destination number")
        void shouldFilterOrphanChoicesBySearchNumber() {
            var storyIdsList = buildDataBase();
            var storyId = storyIdsList.get(0);
            var userId = storyIdsList.get(2);

            when(repositoryUtils.getOffset(1, 10)).thenReturn(0);

            PageableResultDTO<List<Integer>> result =
                    paragraphRepository.searchOrphanChoicesByStory(
                            storyId,
                            2,
                            1,
                            10,
                            userId
                    );

            assertEquals(1, result.elementCount());
            assertEquals(List.of(2), result.data());
        }
    }
}
