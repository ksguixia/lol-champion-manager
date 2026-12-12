package com.example.lol.config;

import com.example.lol.entity.Champion;
import com.example.lol.entity.ChampionSpell;
import com.example.lol.entity.Favorite;
import com.example.lol.entity.Force;
import com.example.lol.entity.Guide;
import com.example.lol.entity.GuideStatus;
import com.example.lol.entity.HeroRole;
import com.example.lol.entity.Lane;
import com.example.lol.entity.Role;
import com.example.lol.entity.User;
import com.example.lol.repository.ChampionRepository;
import com.example.lol.repository.FavoriteRepository;
import com.example.lol.repository.ForceRepository;
import com.example.lol.repository.GuideRepository;
import com.example.lol.repository.HeroRoleRepository;
import com.example.lol.repository.LaneRepository;
import com.example.lol.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final ForceRepository forceRepository;
    private final HeroRoleRepository heroRoleRepository;
    private final LaneRepository laneRepository;
    private final ChampionRepository championRepository;
    private final UserRepository userRepository;
    private final GuideRepository guideRepository;
    private final FavoriteRepository favoriteRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            ForceRepository forceRepository,
            HeroRoleRepository heroRoleRepository,
            LaneRepository laneRepository,
            ChampionRepository championRepository,
            UserRepository userRepository,
            GuideRepository guideRepository,
            FavoriteRepository favoriteRepository,
            PasswordEncoder passwordEncoder) {
        this.forceRepository = forceRepository;
        this.heroRoleRepository = heroRoleRepository;
        this.laneRepository = laneRepository;
        this.championRepository = championRepository;
        this.userRepository = userRepository;
        this.guideRepository = guideRepository;
        this.favoriteRepository = favoriteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCatalog();
        seedUsers();
        seedGuides();
        seedFavorites();
    }

    private void seedCatalog() {
        if (forceRepository.count() > 0 || heroRoleRepository.count() > 0
                || laneRepository.count() > 0 || championRepository.count() > 0) {
            return;
        }
        log.info("空数据库检测到，开始初始化英雄图鉴基础数据");

        Map<String, HeroRole> roleMap = new HashMap<>();
        for (String name : SeedData.ROLES) {
            HeroRole role = new HeroRole();
            role.setName(name);
            roleMap.put(name, heroRoleRepository.save(role));
        }

        Map<String, Lane> laneMap = new HashMap<>();
        for (String name : SeedData.LANES) {
            Lane lane = new Lane();
            lane.setName(name);
            laneMap.put(name, laneRepository.save(lane));
        }

        Map<String, Force> forceMap = new HashMap<>();
        for (SeedData.RegionSeed region : SeedData.REGIONS) {
            Force force = new Force();
            force.setName(region.name());
            force.setBannerCid(region.bannerCid());
            force.setLore(region.lore());
            forceMap.put(region.name(), forceRepository.save(force));
        }

        for (SeedData.HeroSeed heroSeed : SeedData.HEROES) {
            Champion champion = new Champion();
            champion.setCid(heroSeed.cid());
            champion.setName(heroSeed.name());
            champion.setTitle(heroSeed.title());
            champion.setForce(forceMap.get(heroSeed.force()));
            champion.setRole(roleMap.get(heroSeed.role()));
            champion.setLane(laneMap.get(heroSeed.lane()));
            champion.setDifficulty(heroSeed.difficulty());
            champion.setDescription(heroSeed.description());
            int sortOrder = 0;
            for (SeedData.SpellSeed spellSeed : heroSeed.spells()) {
                ChampionSpell spell = new ChampionSpell();
                spell.setSlotKey(spellSeed.key());
                spell.setName(spellSeed.name());
                spell.setIconFile(spellSeed.file());
                spell.setTip(spellSeed.tip());
                spell.setSortOrder(sortOrder++);
                champion.addSpell(spell);
            }
            championRepository.save(champion);
        }
        log.info("已初始化 {} 个地区、{} 位英雄", SeedData.REGIONS.size(), SeedData.HEROES.size());
    }

    private void seedUsers() {
        if (!userRepository.existsByUsernameIgnoreCase("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setDisplayName("系统管理员");
            admin.setEmail("admin@lol.local");
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);
        }
        if (!userRepository.existsByUsernameIgnoreCase("demo")) {
            User demo = new User();
            demo.setUsername("demo");
            demo.setPassword(passwordEncoder.encode("demo123"));
            demo.setDisplayName("峡谷召唤师");
            demo.setEmail("demo@lol.local");
            demo.setRole(Role.USER);
            demo.setEnabled(true);
            userRepository.save(demo);
        }
    }

    private void seedGuides() {
        if (guideRepository.count() > 0) {
            return;
        }
        User demo = userRepository.findByUsernameIgnoreCase("demo").orElse(null);
        User admin = userRepository.findByUsernameIgnoreCase("admin").orElse(null);
        if (demo == null || admin == null) {
            return;
        }
        saveGuide(demo, admin, "Garen", "上单盖伦对线细节与团战思路",
                "盖伦的核心在于 Q 技能的沉默窗口与 E 技能的持续换血。对线期优先用 Q 接近后接 E 消耗，再用 W 减伤抗住对手反打；六级后注意保留 R 技能斩杀低血量目标。团战中不要第一时间进场，等对手控制技能交出后再从侧翼切入，优先沉默敌方后排或保护己方输出。",
                GuideStatus.APPROVED,
                LocalDateTime.of(2026, 12, 2, 10, 0),
                LocalDateTime.of(2026, 12, 2, 10, 30),
                LocalDateTime.of(2026, 12, 2, 11, 0));
        saveGuide(demo, admin, "Yasuo", "亚索风墙使用与对线消耗技巧",
                "风墙是亚索最关键的生存技能，建议保留给敌方关键飞行技能，而不是用来清兵。对线时利用小兵作为 E 技能跳板积攒剑意，Q 技能第三段配合闪现可以打出出其不意的击飞。团战前先叠满剑意护盾，再寻找机会切入，切忌在没有风墙时正面承受集火。",
                GuideStatus.APPROVED,
                LocalDateTime.of(2026, 12, 3, 14, 0),
                LocalDateTime.of(2026, 12, 3, 14, 20),
                LocalDateTime.of(2026, 12, 3, 15, 0));
        saveGuide(demo, admin, "Jinx", "金克丝团战站位与输出节奏",
                "金克丝前期以稳健发育为主，利用 Q 技能机枪形态补刀，拥有被动后再参与小规模团战。团战开启后先用 W 技能远程减速，E 技能手雷限制突进，待敌方关键控制交出后切换到火箭形态进行范围输出。只要拿到击杀或助攻触发罪恶快感，就可以大胆追击收割。",
                GuideStatus.APPROVED,
                LocalDateTime.of(2026, 12, 4, 9, 30),
                LocalDateTime.of(2026, 12, 4, 10, 0),
                LocalDateTime.of(2026, 12, 4, 11, 0));
        saveGuide(demo, admin, "LeeSin", "盲僧前期节奏与回旋踢入门",
                "盲僧的强势期在前十五分钟。开局规划好野区路线，利用 Q 技能位移快速刷野，三级后寻找线上机会。回旋踢的基础连招是 Q 命中目标后利用眼位或闪现绕到身后，再用 R 技能将目标踢回己方阵型。Gank 时优先帮助有控制或爆发伤害的队友。",
                GuideStatus.APPROVED,
                LocalDateTime.of(2026, 12, 5, 16, 0),
                LocalDateTime.of(2026, 12, 5, 16, 30),
                LocalDateTime.of(2026, 12, 5, 17, 0));
        saveGuide(demo, admin, "Lux", "拉克丝辅助出装与技能连招",
                "拉克丝辅助的核心是 Q 技能的命中率。对线期可以用 E 技能减速封走位，再预判 Q 技能禁锢，配合 ADC 打出一套消耗。团战中注意站位，W 技能给前排提供护盾，E 技能优先覆盖敌方后排，R 技能可用于远距离收割或压低血线。",
                GuideStatus.PENDING,
                LocalDateTime.of(2026, 12, 6, 18, 0),
                LocalDateTime.of(2026, 12, 6, 18, 10),
                null);
        saveGuide(demo, admin, "Ekko", "艾克打野路线草稿",
                "艾克打野需要合理规划前期的刷野路线，利用 W 技能护盾减少损耗。三分钟后可以考虑入侵敌方野区或寻找线上机会，R 技能既能回血也能重置位置，是反打和撤退的关键。后续补充具体路线与符文选择。",
                GuideStatus.DRAFT,
                LocalDateTime.of(2026, 12, 7, 20, 0),
                null,
                null);
    }

    private void saveGuide(
            User author,
            User reviewer,
            String cid,
            String title,
            String content,
            GuideStatus status,
            LocalDateTime createdAt,
            LocalDateTime submittedAt,
            LocalDateTime reviewedAt) {

        Champion champion = championRepository.findByCidIgnoreCase(cid).orElse(null);
        if (champion == null) {
            return;
        }
        Guide guide = new Guide();
        guide.setTitle(title);
        guide.setContent(content);
        guide.setChampion(champion);
        guide.setAuthor(author);
        guide.setStatus(status);
        guide.setCreatedAt(createdAt);
        guide.setUpdatedAt(createdAt);
        guide.setSubmittedAt(submittedAt);
        guide.setReviewedAt(reviewedAt);
        if (status == GuideStatus.APPROVED) {
            guide.setReviewer(reviewer);
        }
        guideRepository.save(guide);
    }

    private void seedFavorites() {
        if (favoriteRepository.count() > 0) {
            return;
        }
        User demo = userRepository.findByUsernameIgnoreCase("demo").orElse(null);
        if (demo == null) {
            return;
        }
        List<String> cids = List.of("Garen", "Yasuo", "Jinx");
        for (String cid : cids) {
            Champion champion = championRepository.findByCidIgnoreCase(cid).orElse(null);
            if (champion != null && !favoriteRepository.existsByUserIdAndChampionId(demo.getId(), champion.getId())) {
                Favorite favorite = new Favorite();
                favorite.setUser(demo);
                favorite.setChampion(champion);
                favoriteRepository.save(favorite);
            }
        }
    }
}
