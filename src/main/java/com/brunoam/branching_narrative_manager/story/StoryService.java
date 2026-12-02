package com.brunoam.branching_narrative_manager.story;

import com.brunoam.branching_narrative_manager.paragraph.Paragraph;
import com.brunoam.branching_narrative_manager.paragraph.ParagraphMapper;
import com.brunoam.branching_narrative_manager.paragraph.dto.FullParagraphDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.story.dto.*;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import com.deepoove.poi.XWPFTemplate;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.output.ByteArrayOutputStream;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
class StoryService {
    private final StoryRepository storyRepository;
    private final StoryMapper storyMapper;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final TemplateEngine templateEngine;
    private final ParagraphMapper paragraphMapper;

    public void createStory(CreateStoryDTO storyDTO) {
        Optional.ofNullable(storyDTO)
                .map(story -> {
                    story = story.toBuilder().plot(cleanPlot(story.plot())).build();
                    var storyEntity = storyMapper.toEntity(story);
                    existsByIdAndTitle(null, storyEntity);
                    var current_user = SecurityUtils.getCurrentUserId();
                    storyEntity.setUsers(userRepository.getReferenceById(current_user));
                    storyRepository.save(storyEntity);
                    return storyEntity;
                }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public PageableResultDTO<List<MinimalStoryDTO>> search(String searchTerm, Integer pageNumber, Integer limit) {
        var current_user = SecurityUtils.getCurrentUserId();
        return storyRepository.searchStories(searchTerm, pageNumber, limit, current_user);
    }

    public StoryDashboardDTO getStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.getByIdAndUsersId(id, SecurityUtils.getCurrentUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));

            Integer paragraphCount = storyRepository.countParagraphsFromStoryByIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer orphanChoicesCount = storyRepository.countOrphanChoicesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer itemCount = storyRepository.countItemsByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer attributeCount = storyRepository.countAttributesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();
            Integer enemyCount = storyRepository.countEnemiesByStoryIdAndUsersId(id, SecurityUtils.getCurrentUserId()).intValue();

            return storyMapper.toStoryDashboardDTO(story, paragraphCount, orphanChoicesCount, itemCount, attributeCount, enemyCount);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public MinimalStoryDTO getMinimalStory(UUID storyId) {
        return Optional.ofNullable(storyId).map(id -> {
            Story story = storyRepository.getByIdAndUsersId(id, SecurityUtils.getCurrentUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + id));
            return storyMapper.toMinimalStoryDTO(story);
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    public void updateStory(UpdateStoryDTO updateStoryDTO) {
        Optional.ofNullable(updateStoryDTO)
                .map(story -> {
                    story = story.toBuilder().plot(cleanPlot(story.plot())).build();
                    return story;
                })
                .map(storyMapper::toEntity)
                .map(story -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    storyRepository.getByIdAndUsersId(story.getId(), userId)
                            .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + story.getId()));

                    story.setUsers(userRepository.getReferenceById(userId));
                    existsByIdAndTitle(story.getId(), story);
                    var storySaved = storyRepository.save(story);
                    log.info("Story updated with id: " + storySaved.getId());
                    return story;
                }).orElseThrow(() -> new IllegalArgumentException("Invalid story data"));
    }

    public void deleteStory(UUID storyId) {
        Optional.ofNullable(storyId).map(id -> {
            var userId = SecurityUtils.getCurrentUserId();
            storyRepository.getByIdAndUsersId(storyId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Story not found with id: " + storyId));

            storyRepository.deleteById(id);
            log.info("Story deleted with id: " + id);
            return id;
        }).orElseThrow(() -> new IllegalArgumentException("Story ID cannot be null"));
    }

    @Transactional(readOnly = true)
    public byte[] export(UUID storyId, String format) throws Exception {
        Story story = storyRepository.findById(storyId).orElseThrow();

        List<FullParagraphDTO> dtos = story.getParagraphs().stream()
                .sorted(Comparator.comparing(Paragraph::getParagraphNumber))
                .map(paragraphMapper::toFullParagraphDTO)
                .toList();

        List<Map<String, Object>> paragraphs = objectMapper.convertValue(
                dtos, new TypeReference<List<Map<String, Object>>>() {});

        paragraphs.forEach(p -> {
            p.put("description", htmlToText((String) p.get("description")));
            List<Map<String, Object>> choices = (List<Map<String, Object>>) p.get("choices");
            if (choices != null) {
                choices.forEach(c -> c.put("description", htmlToText((String) c.get("description"))));
            }
        });

        return format.equals("pdf") ? exportPdf(paragraphs) : exportDocx(paragraphs);
    }

    private byte[] exportDocx(List<Map<String, Object>> paragraphs) throws Exception {
        Map<String, Object> data = Map.of("paragraphs", paragraphs);
        try (var in = new ClassPathResource("templates/storyTemplateDoc.docx").getInputStream();
             var tpl = XWPFTemplate.compile(in).render(data);
             var out = new ByteArrayOutputStream()) {
            tpl.write(out);
            return out.toByteArray();
        }
    }

    private byte[] exportPdf(List<Map<String, Object>> paragraphs) throws Exception {
        Context ctx = new Context();
        ctx.setVariable("paragraphs", paragraphs);
        String html = templateEngine.process("storyTemplatePdf", ctx);
        try (var out = new ByteArrayOutputStream()) {
            new PdfRendererBuilder().withHtmlContent(html, null).toStream(out).run();
            return out.toByteArray();
        }
    }

    private void existsByIdAndTitle(UUID storyId, Story story) {
        storyRepository.findByTitleAndUsersId(story.getTitle(), SecurityUtils.getCurrentUserId())
                .ifPresent(existingStory -> {
                    if (!Objects.equals(existingStory.getId(), storyId)) {
                        throw new IllegalArgumentException("A story with this title already exists");
                    }
                });
    }

    private String cleanPlot(String plot) {
        return Jsoup.clean(plot, Safelist.basic());
    }

    private String htmlToText(String html) {
        if (html == null) return "";
        Document doc = Jsoup.parse(html);
        doc.select("br").after("\n");
        doc.select("p, div, li").after("\n");
        return doc.body().wholeText().trim();
    }
}
