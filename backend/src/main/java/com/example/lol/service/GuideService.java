package com.example.lol.service;

import com.example.lol.dto.PageResponse;
import com.example.lol.dto.guide.GuideRequest;
import com.example.lol.dto.guide.GuideResponse;
import com.example.lol.dto.guide.GuideReviewRequest;
import com.example.lol.entity.Champion;
import com.example.lol.entity.Guide;
import com.example.lol.entity.GuideStatus;
import com.example.lol.entity.Role;
import com.example.lol.entity.User;
import com.example.lol.exception.ApiException;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.GuideRepository;
import com.example.lol.security.CurrentUserService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class GuideService {

    private final GuideRepository guideRepository;
    private final ChampionRepository championRepository;
    private final CurrentUserService currentUserService;

    public GuideService(
            GuideRepository guideRepository,
            ChampionRepository championRepository,
            CurrentUserService currentUserService) {
        this.guideRepository = guideRepository;
        this.championRepository = championRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public PageResponse<GuideResponse> list(
            String keyword,
            String status,
            Long championId,
            boolean mine,
            Integer page,
            Integer size) {

        User current = currentUserService.currentUser().orElse(null);
        boolean admin = current != null && current.getRole() == Role.ADMIN;
        if (mine && current == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        Specification<Guide> specification = buildSpecification(
                keyword, status, championId, mine, admin, current);
        int pageNumber = page == null ? 0 : Math.max(page, 0);
        int pageSize = size == null ? 10 : Math.min(Math.max(size, 1), 100);
        Page<Guide> result = guideRepository.findAll(
                specification,
                PageRequest.of(pageNumber, pageSize,
                        Sort.by(Sort.Direction.DESC, "updatedAt", "id")));
        return PageResponse.of(result.map(GuideResponse::from));
    }

    @Transactional(readOnly = true)
    public GuideResponse detail(Long id) {
        Guide guide = findGuide(id);
        User current = currentUserService.currentUser().orElse(null);
        boolean owner = current != null && guide.getAuthor().getId().equals(current.getId());
        boolean admin = current != null && current.getRole() == Role.ADMIN;
        if (guide.getStatus() != GuideStatus.APPROVED && !owner && !admin) {
            if (current == null) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "请先登录");
            }
            throw new ApiException(HttpStatus.FORBIDDEN, "无权查看该攻略");
        }
        return GuideResponse.from(guide);
    }

    @Transactional
    public GuideResponse create(GuideRequest request) {
        User author = currentUserService.requireUser();
        Champion champion = championRepository.findById(request.championId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "关联英雄不存在"));
        Guide guide = new Guide();
        guide.setTitle(request.title().trim());
        guide.setContent(request.content().trim());
        guide.setChampion(champion);
        guide.setAuthor(author);
        guide.setStatus(GuideStatus.DRAFT);
        guideRepository.saveAndFlush(guide);
        return GuideResponse.from(guide);
    }

    @Transactional
    public GuideResponse update(Long id, GuideRequest request) {
        Guide guide = findGuide(id);
        User current = currentUserService.requireUser();
        if (!isOwner(guide, current) && current.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能编辑自己的攻略");
        }
        if (guide.getStatus() != GuideStatus.DRAFT && guide.getStatus() != GuideStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, "当前状态不可编辑");
        }
        Champion champion = championRepository.findById(request.championId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "关联英雄不存在"));
        guide.setTitle(request.title().trim());
        guide.setContent(request.content().trim());
        guide.setChampion(champion);
        guideRepository.saveAndFlush(guide);
        return GuideResponse.from(guide);
    }

    @Transactional
    public GuideResponse submit(Long id) {
        Guide guide = findGuide(id);
        User current = currentUserService.requireUser();
        if (!isOwner(guide, current)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能提交自己的攻略");
        }
        if (guide.getStatus() != GuideStatus.DRAFT && guide.getStatus() != GuideStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, "草稿或已驳回的攻略才能提交审核");
        }
        guide.setStatus(GuideStatus.PENDING);
        guide.setRejectReason(null);
        guide.setReviewer(null);
        guide.setReviewedAt(null);
        guide.setSubmittedAt(LocalDateTime.now());
        guideRepository.saveAndFlush(guide);
        return GuideResponse.from(guide);
    }

    @Transactional
    public GuideResponse review(Long id, GuideReviewRequest request) {
        User reviewer = currentUserService.requireAdmin();
        Guide guide = findGuide(id);
        if (guide.getStatus() != GuideStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "只有待审核攻略才能审核");
        }
        if (!Boolean.TRUE.equals(request.approved())
                && !StringUtils.hasText(request.reason())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "驳回时必须填写驳回原因");
        }
        if (Boolean.TRUE.equals(request.approved())) {
            guide.setStatus(GuideStatus.APPROVED);
            guide.setRejectReason(null);
        } else {
            guide.setStatus(GuideStatus.REJECTED);
            guide.setRejectReason(request.reason().trim());
        }
        guide.setReviewer(reviewer);
        guide.setReviewedAt(LocalDateTime.now());
        guideRepository.saveAndFlush(guide);
        return GuideResponse.from(guide);
    }

    @Transactional
    public void delete(Long id) {
        Guide guide = findGuide(id);
        User current = currentUserService.requireUser();
        boolean admin = current.getRole() == Role.ADMIN;
        if (!admin && !isOwner(guide, current)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能删除自己的攻略");
        }
        if (!admin && guide.getStatus() != GuideStatus.DRAFT && guide.getStatus() != GuideStatus.REJECTED) {
            throw new ApiException(HttpStatus.CONFLICT, "已提交或已发布的攻略不可删除");
        }
        guideRepository.delete(guide);
    }

    private Specification<Guide> buildSpecification(
            String keyword,
            String status,
            Long championId,
            boolean mine,
            boolean admin,
            User current) {

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (mine) {
                predicates.add(builder.equal(root.get("author").get("id"), current.getId()));
                if (StringUtils.hasText(status)) {
                    predicates.add(builder.equal(root.get("status"), parseStatus(status)));
                }
            } else if (admin) {
                if (StringUtils.hasText(status)) {
                    predicates.add(builder.equal(root.get("status"), parseStatus(status)));
                }
            } else {
                predicates.add(builder.equal(root.get("status"), GuideStatus.APPROVED));
            }
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("title")), like),
                        builder.like(builder.lower(root.get("champion").get("name")), like)));
            }
            if (championId != null) {
                predicates.add(builder.equal(root.get("champion").get("id"), championId));
            }
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Guide findGuide(Long id) {
        return guideRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "攻略不存在"));
    }

    private boolean isOwner(Guide guide, User user) {
        return guide.getAuthor().getId().equals(user.getId());
    }

    private GuideStatus parseStatus(String status) {
        try {
            return GuideStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "攻略状态不正确");
        }
    }
}
