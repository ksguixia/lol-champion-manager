package com.example.lol.service;

import com.example.lol.dto.PageResponse;
import com.example.lol.dto.champion.ChampionDetail;
import com.example.lol.dto.champion.ChampionRequest;
import com.example.lol.dto.champion.ChampionSummary;
import com.example.lol.dto.champion.ImportResult;
import com.example.lol.dto.champion.SpellInput;
import com.example.lol.entity.Champion;
import com.example.lol.entity.ChampionSpell;
import com.example.lol.entity.Force;
import com.example.lol.entity.HeroRole;
import com.example.lol.entity.Lane;
import com.example.lol.exception.ApiException;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.FavoriteRepository;
import com.example.lol.repository.ForceRepository;
import com.example.lol.repository.GuideRepository;
import com.example.lol.repository.HeroRoleRepository;
import com.example.lol.repository.LaneRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ChampionService {

    private static final Set<String> DEFAULT_SLOTS = Set.of("被动", "Q", "W", "E", "R");

    private final ChampionRepository championRepository;
    private final ForceRepository forceRepository;
    private final HeroRoleRepository heroRoleRepository;
    private final LaneRepository laneRepository;
    private final GuideRepository guideRepository;
    private final FavoriteRepository favoriteRepository;

    public ChampionService(
            ChampionRepository championRepository,
            ForceRepository forceRepository,
            HeroRoleRepository heroRoleRepository,
            LaneRepository laneRepository,
            GuideRepository guideRepository,
            FavoriteRepository favoriteRepository) {
        this.championRepository = championRepository;
        this.forceRepository = forceRepository;
        this.heroRoleRepository = heroRoleRepository;
        this.laneRepository = laneRepository;
        this.guideRepository = guideRepository;
        this.favoriteRepository = favoriteRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ChampionSummary> list(
            String keyword,
            Long forceId,
            Long roleId,
            Long laneId,
            Integer minDifficulty,
            Integer maxDifficulty,
            Integer page,
            Integer size) {

        int pageNumber = page == null ? 0 : Math.max(page, 0);
        int pageSize = size == null ? 12 : Math.min(Math.max(size, 1), 100);
        Specification<Champion> specification = buildSpecification(
                keyword, forceId, roleId, laneId, minDifficulty, maxDifficulty);
        Page<Champion> result = championRepository.findAll(
                specification,
                PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.ASC, "id")));
        return PageResponse.of(result.map(ChampionSummary::from));
    }

    @Transactional(readOnly = true)
    public List<ChampionSummary> featured(int limit) {
        int pageSize = Math.min(Math.max(limit, 1), 20);
        Page<Champion> result = championRepository.findAll(
                PageRequest.of(0, pageSize, Sort.by(Sort.Direction.ASC, "id")));
        return result.getContent().stream().map(ChampionSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public ChampionDetail detail(Long id) {
        Champion champion = championRepository.findDetailById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "英雄不存在"));
        return ChampionDetail.from(champion);
    }

    @Transactional
    public ChampionDetail create(ChampionRequest request) {
        Champion champion = new Champion();
        String cid = normalizeNewCid(request.cid());
        champion.setCid(cid);
        applyFields(champion, request);
        if (request.spells() != null && !request.spells().isEmpty()) {
            applySpells(champion, request.spells());
        } else {
            applyDefaultSpells(champion);
        }
        championRepository.saveAndFlush(champion);
        return ChampionDetail.from(champion);
    }

    @Transactional
    public ChampionDetail update(Long id, ChampionRequest request) {
        Champion champion = championRepository.findDetailById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "英雄不存在"));
        if (StringUtils.hasText(request.cid())) {
            String cid = request.cid().trim();
            validateCid(cid);
            if (!cid.equalsIgnoreCase(champion.getCid()) && championRepository.existsByCidIgnoreCase(cid)) {
                throw new ApiException(HttpStatus.CONFLICT, "图片标识已存在");
            }
            champion.setCid(cid);
        }
        applyFields(champion, request);
        if (request.spells() != null && !request.spells().isEmpty()) {
            applySpells(champion, request.spells());
        }
        championRepository.saveAndFlush(champion);
        return ChampionDetail.from(champion);
    }

    @Transactional
    public void delete(Long id) {
        Champion champion = championRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "英雄不存在"));
        if (guideRepository.existsByChampionId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "该英雄存在关联攻略，请先处理攻略后再删除");
        }
        favoriteRepository.deleteByChampionId(id);
        championRepository.delete(champion);
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv(
            String keyword,
            Long forceId,
            Long roleId,
            Long laneId,
            Integer minDifficulty,
            Integer maxDifficulty) {

        List<Champion> champions = championRepository.findAll(
                buildSpecification(keyword, forceId, roleId, laneId, minDifficulty, maxDifficulty),
                Sort.by(Sort.Direction.ASC, "id"));
        StringBuilder builder = new StringBuilder();
        builder.append("cid,name,title,force,role,lane,difficulty,description\n");
        for (Champion champion : champions) {
            builder.append(csvCell(champion.getCid())).append(',')
                    .append(csvCell(champion.getName())).append(',')
                    .append(csvCell(champion.getTitle())).append(',')
                    .append(csvCell(champion.getForce().getName())).append(',')
                    .append(csvCell(champion.getRole().getName())).append(',')
                    .append(csvCell(champion.getLane().getName())).append(',')
                    .append(champion.getDifficulty()).append(',')
                    .append(csvCell(champion.getDescription())).append('\n');
        }
        byte[] content = builder.toString().getBytes(StandardCharsets.UTF_8);
        byte[] withBom = new byte[content.length + 3];
        withBom[0] = (byte) 0xEF;
        withBom[1] = (byte) 0xBB;
        withBom[2] = (byte) 0xBF;
        System.arraycopy(content, 0, withBom, 3, content.length);
        return withBom;
    }

    @Transactional
    public ImportResult importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请选择要导入的 CSV 文件");
        }
        String filename = file.getOriginalFilename();
        if (filename != null && !filename.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "仅支持 .csv 文件");
        }

        List<String> lines = readLines(file);
        int firstDataIndex = -1;
        for (int i = 0; i < lines.size(); i++) {
            String line = i == 0 ? stripBom(lines.get(i)) : lines.get(i);
            if (StringUtils.hasText(line)) {
                List<String> header = parseCsvLine(line);
                if (header.isEmpty() || !"cid".equalsIgnoreCase(header.get(0).trim())) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "CSV 表头不正确，应为：cid,name,title,force,role,lane,difficulty,description");
                }
                firstDataIndex = i + 1;
                break;
            }
        }
        if (firstDataIndex < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CSV 文件为空");
        }

        int imported = 0;
        int updated = 0;
        List<String> errors = new ArrayList<>();
        for (int i = firstDataIndex; i < lines.size(); i++) {
            String line = i == 0 ? stripBom(lines.get(i)) : lines.get(i);
            int rowNumber = i + 1;
            if (!StringUtils.hasText(line)) {
                continue;
            }
            try {
                List<String> cells = parseCsvLine(line);
                if (cells.size() < 7) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "列数不足，至少需要 7 列");
                }
                String cid = cleanCell(cells, 0);
                String name = cleanCell(cells, 1);
                String title = cleanCell(cells, 2);
                String forceName = cleanCell(cells, 3);
                String roleName = cleanCell(cells, 4);
                String laneName = cleanCell(cells, 5);
                String difficultyText = cleanCell(cells, 6);
                String description = cleanCell(cells, 7);
                if (!StringUtils.hasText(name)) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "英雄名称不能为空");
                }
                int difficulty;
                try {
                    difficulty = Integer.parseInt(difficultyText);
                } catch (NumberFormatException ex) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "难度必须为 1-10 的整数");
                }
                if (difficulty < 1 || difficulty > 10) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "难度必须为 1-10 的整数");
                }
                Force force = forceRepository.findByNameIgnoreCase(forceName)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "地区不存在：" + forceName));
                HeroRole role = heroRoleRepository.findByNameIgnoreCase(roleName)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "定位不存在：" + roleName));
                Lane lane = laneRepository.findByNameIgnoreCase(laneName)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "分路不存在：" + laneName));

                ChampionRequest request = new ChampionRequest(
                        StringUtils.hasText(cid) ? cid : null,
                        name,
                        title,
                        force.getId(),
                        role.getId(),
                        lane.getId(),
                        difficulty,
                        description,
                        null);
                Champion existing = StringUtils.hasText(cid)
                        ? championRepository.findByCidIgnoreCase(cid).orElse(null)
                        : championRepository.findByNameIgnoreCase(name).orElse(null);
                if (existing != null) {
                    update(existing.getId(), request);
                    updated++;
                } else {
                    create(request);
                    imported++;
                }
            } catch (ApiException ex) {
                errors.add("第 " + rowNumber + " 行：" + ex.getMessage());
            } catch (RuntimeException ex) {
                errors.add("第 " + rowNumber + " 行：数据格式错误");
            }
        }
        return new ImportResult(imported, updated, errors);
    }

    private List<String> readLines(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "读取 CSV 文件失败");
        }
    }

    private void applyFields(Champion champion, ChampionRequest request) {
        champion.setName(request.name().trim());
        champion.setTitle(trimToNull(request.title()));
        champion.setForce(forceRepository.findById(request.forceId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "所属地区不存在")));
        champion.setRole(heroRoleRepository.findById(request.roleId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "英雄定位不存在")));
        champion.setLane(laneRepository.findById(request.laneId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "推荐分路不存在")));
        champion.setDifficulty(request.difficulty());
        champion.setDescription(trimToNull(sanitizeSingleLine(request.description())));
    }

    private void applySpells(Champion champion, List<SpellInput> inputs) {
        if (inputs.size() > 10) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "技能数量不能超过 10 个");
        }
        champion.getSpells().clear();
        int index = 0;
        for (SpellInput input : inputs) {
            if (input == null) {
                continue;
            }
            ChampionSpell spell = new ChampionSpell();
            spell.setSlotKey(input.key().trim());
            spell.setName(input.name().trim());
            spell.setIconFile(trimToNull(input.file()));
            spell.setTip(trimToNull(sanitizeSingleLine(input.tip())));
            spell.setSortOrder(index++);
            champion.addSpell(spell);
        }
    }

    private void applyDefaultSpells(Champion champion) {
        champion.getSpells().clear();
        String[][] defaults = {
                {"被动", "坚韧"},
                {"Q", "技能一"},
                {"W", "技能二"},
                {"E", "技能三"},
                {"R", "终极技能"}
        };
        int index = 0;
        for (String[] item : defaults) {
            ChampionSpell spell = new ChampionSpell();
            spell.setSlotKey(item[0]);
            spell.setName(item[1]);
            spell.setTip("技能说明待补充。");
            spell.setSortOrder(index++);
            champion.addSpell(spell);
        }
    }

    private String normalizeNewCid(String cid) {
        if (StringUtils.hasText(cid)) {
            String normalized = cid.trim();
            validateCid(normalized);
            if (championRepository.existsByCidIgnoreCase(normalized)) {
                throw new ApiException(HttpStatus.CONFLICT, "图片标识已存在");
            }
            return normalized;
        }
        String generated = "CUSTOM_" + System.currentTimeMillis();
        while (championRepository.existsByCidIgnoreCase(generated)) {
            generated = "CUSTOM_" + System.nanoTime();
        }
        return generated;
    }

    private void validateCid(String cid) {
        if (!cid.matches("[A-Za-z0-9_]+")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "图片标识只能包含字母、数字和下划线");
        }
        if (cid.length() > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "图片标识最多 50 个字符");
        }
    }

    private Specification<Champion> buildSpecification(
            String keyword,
            Long forceId,
            Long roleId,
            Long laneId,
            Integer minDifficulty,
            Integer maxDifficulty) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("name")), like),
                        builder.like(builder.lower(root.get("title")), like),
                        builder.like(builder.lower(root.get("cid")), like)));
            }
            if (forceId != null) {
                predicates.add(builder.equal(root.get("force").get("id"), forceId));
            }
            if (roleId != null) {
                predicates.add(builder.equal(root.get("role").get("id"), roleId));
            }
            if (laneId != null) {
                predicates.add(builder.equal(root.get("lane").get("id"), laneId));
            }
            if (minDifficulty != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("difficulty"), minDifficulty));
            }
            if (maxDifficulty != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("difficulty"), maxDifficulty));
            }
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static String csvCell(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                cells.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        cells.add(current.toString());
        return cells;
    }

    private static String stripBom(String value) {
        return value != null && !value.isEmpty() && value.charAt(0) == '\uFEFF' ? value.substring(1) : value;
    }

    private static String cleanCell(List<String> cells, int index) {
        return index < cells.size() ? cells.get(index).trim() : "";
    }

    private static String sanitizeSingleLine(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("\r", " ").replace("\n", " ").trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
