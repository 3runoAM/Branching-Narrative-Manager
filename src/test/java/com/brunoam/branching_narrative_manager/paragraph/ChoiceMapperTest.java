package com.brunoam.branching_narrative_manager.paragraph;


import com.brunoam.branching_narrative_manager.item.Item;
import com.brunoam.branching_narrative_manager.item.ItemMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.ChoiceDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ChoiceMapperTest {

    private final ChoiceMapper choiceMapper = Mappers.getMapper(ChoiceMapper.class);

    private final ItemMapper itemMapper = Mappers.getMapper(ItemMapper.class);

    private final RequirementMapper requirementMapper = Mappers.getMapper(RequirementMapper.class);

    private final String ID_A = "2c689f48-711f-49f8-bc24-f6a5490c3879";

    private final String ID_B = "3c689f48-711f-49f8-bc24-f6a5490c3879";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(choiceMapper, "requirementMapper", requirementMapper);
        ReflectionTestUtils.setField(requirementMapper, "itemMapper", itemMapper);
    }

    private Choice getChoice() {
        Choice choice = new Choice();
        choice.setId(UUID.fromString(ID_A));
        choice.setDestinationNumber(1);
        choice.setDescription("Test Choice");

        Item item = new Item();
        item.setId(UUID.fromString(ID_B));
        item.setName("Item test");

        Requirement requirement = new Requirement();
        requirement.setId(UUID.fromString(ID_B));
        requirement.setOperationChoiceRequirement(OperationChoiceRequirement.EQUAL);
        requirement.setItem(item);

        choice.setRequirements(List.of(requirement));
        return choice;
    }

    @Nested
    class ToDTO {
        @Test
        @DisplayName("Should map Choice to ChoiceDTO correctly")
        void shouldMapChoiceToChoiceDTOCorrectly() {
            Choice choice = getChoice();

            ChoiceDTO choiceDTO = choiceMapper.toDTO(choice);

            assertEquals(choice.getDestinationNumber(), choiceDTO.destinationNumber());
            assertEquals(choice.getDescription(), choiceDTO.description());
            assertEquals(choice.getRequirements().size(), choiceDTO.requirements().size());
        }

        @Test
        @DisplayName("Should map Choice with null requirements to ChoiceDTO with null requirements")
        void shouldMapChoiceWithNullRequirementsToChoiceDTOWithNullRequirements() {
            Choice choice = getChoice();
            choice.setRequirements(null);

            ChoiceDTO choiceDTO = choiceMapper.toDTO(choice);

            assertNull(choiceDTO.requirements());
        }

        @Test
        @DisplayName("Should map null Choice to null ChoiceDTO")
        void shouldMapNullChoiceToNullChoiceDTO() {
            ChoiceDTO choiceDTO = choiceMapper.toDTO(null);

            assertNull(choiceDTO);
        }
    }


    @Nested
    class toEntity {
        @Test
        @DisplayName("Should map ChoiceDTO to Choice correctly")
        void shouldMapChoiceDTOToChoiceCorrectly() {
            Choice choice = getChoice();
            ChoiceDTO choiceDTO = choiceMapper.toDTO(choice);

            Choice mappedChoice = choiceMapper.toEntity(choiceDTO);

            assertEquals(choiceDTO.destinationNumber(), mappedChoice.getDestinationNumber());
            assertEquals(choiceDTO.description(), mappedChoice.getDescription());
            assertEquals(choiceDTO.requirements().size(), mappedChoice.getRequirements().size());
        }

        @Test
        @DisplayName("Should map ChoiceDTO with null requirements to Choice with null requirements")
        void shouldMapChoiceDTOWithNullRequirementsToChoiceWithNullRequirements() {
            Choice choice = getChoice();
            choice.setRequirements(null);
            ChoiceDTO choiceDTO = choiceMapper.toDTO(choice);

            Choice mappedChoice = choiceMapper.toEntity(choiceDTO);

            assertNull(mappedChoice.getRequirements());
        }

        @Test
        @DisplayName("Should map null ChoiceDTO to null Choice")
        void shouldMapNullChoiceDTOToNullChoice() {
            Choice mappedChoice = choiceMapper.toEntity(null);

            assertNull(mappedChoice);
        }
    }
}
