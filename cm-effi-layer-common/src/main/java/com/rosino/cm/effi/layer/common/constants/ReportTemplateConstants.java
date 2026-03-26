package com.rosino.cm.effi.layer.common.constants;

import lombok.Data;
import java.util.*;

/**
 * 年度报告文案常量库
 */
public class ReportTemplateConstants {

    /**
     * 页面模组结构
     */
    @Data
    public static class PageTemplate {
        private String title;
        private String subTitle;
        private String content;
        private String annotation;     // 【注解】
        private String goldenSentence; // 【金句】
        private String highlight;      // 【高光时刻】
        private List<String> tags;     // 【标签】
        private String footer;         // 【落款/寄语】

        public PageTemplate() {}

        public PageTemplate(String content) {
            this.content = content;
        }
    }

    // Role -> Map<PageId, Template>
    public static final Map<String, Map<String, PageTemplate>> ROLE_TEMPLATES = new HashMap<>();

    static {
        // --- 统一全局内容 ---
        String openingTitle = "国耀十年 感谢有您";
        String openingSubTitle = "我们的十年同行路 藏在这份温暖账单里";
        String openingFooter = "国耀同行者 ·专属印记";

        String newOpening = "亲爱的国耀小伙伴：\n2025已悄悄离去\n当您正忙着创建新的计划\n——不妨先停一停\n初识的兴奋\n宏图的拼搏\n成功的激情\n都值得留存在册\n\n让我们一起回顾这难忘的一年";

        String oldOpening = "时光如笔，镌刻十年荣光；同行如炬，照亮前行征途。\n" +
                "回首过去十年，我们见证时代浪潮奔涌，亲历国之荣耀绽放；更有幸，与每一个“您”并肩，把信任化作动力，把陪伴写成篇章。\n" +
                "今天，这份为您专属定制的年度账单，想和您一起回望：我们携手走过的那些日子，那些藏在时光里的感动与坚守，那些属于您我的共同印记。\n" +
                "翻开它，让我们重新遇见，那些温暖的同行时光。";

        // --- 前台 (1228版) ---
        Map<String, PageTemplate> frontline = new HashMap<>();
        frontline.put("START", createBase("开场", openingTitle, openingSubTitle, null, openingFooter));
        frontline.put("INDEX", createBase("首页", null, null, newOpening, null));

        frontline.put("P1", createFull("P1：初见与陪伴", "Hi,{name}\n{entryDate}首次相遇\n我们共同陪伴了{entryDays}天", null, "感谢有您，一路相随", null, null));
        frontline.put("P2", createFull("P2：连接与协作", "2025，您在企业微信\n与{interactNum}个伙伴沟通了业务\n处理了{msgNum}次会话,{surpassMsg}", null, "真诚的服务，耐心的沟通，优秀的您", null, null));
        // P3: 足迹 (动态判定，若出差为0则走中台逻辑)
        frontline.put("P3", createFull("P3：足迹与忙碌", "{p3Content}", null, "{p3GoldenSentence}", null, null));
        // P4: 奋斗 (最晚行为)
        frontline.put("P4", createFull("P4：奋斗与时刻", "还记得吗，{p4Time}，{p4Action}。坚守，只为那一份承诺", null, "忙碌的日子里，也请多多保重身体", null, null));
        // P5: 投入 (优先发起流程)
        frontline.put("P5", createFull("P5：投入与专注", "{p5Content}", null, "{p5GoldenSentence}", null, null));

        addCommonEnd(frontline, "前台");
        ROLE_TEMPLATES.put("前台", frontline);

        // --- 中台 (1228版) ---
        Map<String, PageTemplate> middle = new HashMap<>();
        middle.put("START", frontline.get("START"));
        middle.put("INDEX", frontline.get("INDEX"));

        middle.put("P1", createFull("P1：初见与陪伴", "Hi,{name}\n{entryDate}首次相遇\n我们共同陪伴了{entryDays}天", null, "感谢有您，一路相随", null, null));
        middle.put("P2", createFull("P2：连接与协作", "2025，您在企业微信\n与{interactNum}个伙伴沟通了业务\n加入了{groupNum}个群\n处理了{msgNum}次会话,{surpassMsg}", null, "红点一次次闪烁和熄灭，推动了业务运转的齿轮", null, null));
        middle.put("P3", frontline.get("P3")); // 复用 P3 动态逻辑
        middle.put("P4", frontline.get("P4")); // 复用 P4 极值逻辑
        middle.put("P5", createFull("P5：投入与专注", "{p5Content}", null, "{p5GoldenSentence}", null, null));

        addCommonEnd(middle, "中台");
        ROLE_TEMPLATES.put("中台", middle);

        // --- 后台 (1228版) ---
        Map<String, PageTemplate> back = new HashMap<>();
        back.put("START", frontline.get("START"));
        back.put("INDEX", frontline.get("INDEX"));

        back.put("P1", createFull("P1：初见与陪伴", "Hi,{name}\n{entryDate}首次相遇\n我们共同陪伴了{entryDays}天", null, "感谢有您，一路相随", null, null));
        back.put("P2", createFull("P2：连接与协作", "2025，您在企业微信\n与{interactNum}个伙伴沟通了业务\n加入了{groupNum}个群\n处理了{msgNum}次会话，{surpassMsg}", null, "红点一次次闪烁和熄灭，推动了业务运转的齿轮", null, null));
        back.put("P3", frontline.get("P3"));
        back.put("P4", frontline.get("P4"));
        back.put("P5", middle.get("P5"));

        addCommonEnd(back, "后台");
        ROLE_TEMPLATES.put("后台", back);

        // --- 信息部 (1229版) ---
        Map<String, PageTemplate> it = new HashMap<>();
        it.put("START", createBase("开场", openingTitle, openingSubTitle, null, openingFooter));
        it.put("INDEX", createBase("首页", null, null, newOpening, null));

        it.put("P1", createFull("P1：初见与陪伴", "Hi,{name}\n{entryDate}首次相遇\n我们共同陪伴了{entryDays}天", null, "感谢有您，一路相随", null, null));
        it.put("P2", createFull("P2：连接与协作", "2025，您在 {groupNum} 个技术群里挥斥方遒。与 {interactNum} 位同事探讨需求。{p2OvertimeWording}", null, "咖啡是续命的，上线是续梦的。", null, null));
        it.put("P3", createFull("P3：奋斗与时刻", "{latestDate} {latestTime}，屏幕微光映照着您的脸庞。那是系统上线前的冲刺时刻。您也见过 {earliestTime} 的公司，那是修复紧急Bug的清晨。", null, "没有一个Bug，能活过今晚。", null, null));
        it.put("P4", createFull("P4：足迹与忙碌", "您的逻辑，是公司的骨架。这一年，您参与建设 {systemNum} 个核心项目，推动了 {iterationNum} 次版本更新。每一次 Update，都是体验的进化。", null, "不仅修Bug，更是在修筑未来。", null, null));
        it.put("P5", createFull("P5：投入与专注", "{p5WorkTimeWording}", null, null, "看不见的精益求精，撑起了看得见的亮眼数字。", null));

        addCommonEnd(it, "信息部");
        ROLE_TEMPLATES.put("信息部", it);

        // --- 经营班子 (原有) ---
        Map<String, PageTemplate> boss = new HashMap<>();
        boss.put("START", createBase("开场", openingTitle, openingSubTitle, null, openingFooter));
        boss.put("INDEX", createBase("首页", null, null, oldOpening, null));
        boss.put("P1", createFull("P1：初见与陪伴", "Hi,{name}。{entryDate}入职，相伴{entryDays}天。您以战略远见掌舵航向，每一份日夜统筹皆为发展基石，感恩同行，2026共启新程！", null, null, null, null));
        boss.put("P2", createFull("P2：连接与协作", "您是公司经营发展和战略落地的掌舵人，在{groupNum}个企微群运筹帷幄，统筹{oaNum}个OA推进流程。每一次部署都凝聚合力，每一步引领皆为长远，感恩2025年领航，2026共赴新辉煌！", null, null, null, null));
        boss.put("P3", createFull("P3：奋斗与时刻", "{month}月{day}日 {latestTime}您仍在岗位上统筹工作。日夜坚守的担当，筑牢发展根基。辛苦了！", null, "掌舵前行之余，别忘留足休憩时光，照顾好自己", null, null));
        boss.put("P4", createFull("P4：足迹与忙碌", "您的专业研判，为发展筑牢防线。本年度统筹审批 {processNum}项战略业务，每一次精准把控都护航合规前行。", null, null, null, null));
        boss.put("P5", createFull("P5：投入与专注", "效率背后，是高度的责任心。您的平均审批时效{avgTime} 小时，超越了 {surpassRate}%全员的同事。在业务洪峰的{peakMonth}月份，您保障了 {peakCount}个流程平稳过境。", null, null, "您是业务爆发背后的定海神针", null));
        addCommonEnd(boss, "经营班子");
        ROLE_TEMPLATES.put("经营班子", boss);
    }

    private static PageTemplate createBase(String title, String mainTitle, String subTitle, String content, String footer) {
        PageTemplate t = new PageTemplate();
        t.setTitle(title);
        t.setContent(content);
        t.setSubTitle(subTitle);
        t.setFooter(footer);
        return t;
    }

    private static PageTemplate createFull(String title, String content, String annotation, String goldenSentence, String highlight, List<String> tags) {
        PageTemplate t = new PageTemplate();
        t.setTitle(title);
        t.setContent(content);
        t.setAnnotation(annotation);
        t.setGoldenSentence(goldenSentence);
        t.setHighlight(highlight);
        t.setTags(tags);
        return t;
    }

    private static void addCommonEnd(Map<String, PageTemplate> map, String role) {
        // P6 专属致谢 (1228版)
        PageTemplate p6 = new PageTemplate();
        p6.setTitle("结语：专属致谢·感恩有您");
        p6.setContent("致 {name}：\n国耀同行，温暖相伴\n\n谢谢您，以信任为桥，始终如一\n谢谢您，在岗位上倾尽全力，用专业点亮征程\n谢谢您，与我们同心同向，让岁月既有荣光，更有温度\n\n您是国耀十年里最珍贵的馈赠，每段同行，都值得一生铭记。");
        map.put("P6", p6);

        // P7 年度寄语
        PageTemplate p7 = new PageTemplate();
        p7.setTitle("P7：年度寄语");
        p7.setContent("2025的每一天\n都因为有您，而更加笃定\n----------------------------------\n2026，愿您\n\n{randomWish}\n\n国耀十年，因您而温暖\n下一个十年，愿我们继续相伴，共赴更璀璨的明天！");
        map.put("P7", p7);

        // P8 年度人设 (含指标文字)
        PageTemplate p8 = new PageTemplate();
        p8.setTitle("P8：年度关键词");
        p8.setContent("{p8Metrics}\n\n年度关键词：「 {p8Keyword} 」\n荣誉称号：{p8Honor}\n\n{p8Wish}");
        map.put("P8", p8);
    }

    // P8 指标寄语模板 (1230版 - 对齐最新 wenan.txt)
    public static final Map<String, String> P8_METRIC_TEMPLATES = new HashMap<>();
    static {
        // 前台：沟通+出差+最晚+登录+峰值申请
        P8_METRIC_TEMPLATES.put("前台", "与{interactNum}个伙伴沟通了业务，处理了{msgNum}次会话\n出差了{travelCount}次，在{travelCityCount}个城市留下了足迹\n{latestDate} {latestTime}，{latestActionName}\n{loginCountName}{peakMonth}月发起流程最多，共发起{peakCount}次申请");
        // 中台：沟通+群+OA+业务系统+最晚+登录+峰值审批
        P8_METRIC_TEMPLATES.put("中台", "与{interactNum}个伙伴沟通了业务，加入了{groupNum}个群，处理了{msgNum}次会话\n处理了{oaNum}个OA流程{bisPart}\n{latestDate} {latestTime}，{latestActionName}\n{loginCountName}{peakMonth}月审批流程最多，共处理{peakCount}个流程审批");
        // 后台：同中台
        P8_METRIC_TEMPLATES.put("后台", "与{interactNum}个伙伴沟通了业务，加入了{groupNum}个群，处理了{msgNum}次会话\n处理了{oaNum}个OA流程{bisPart}\n{latestDate} {latestTime}，{latestActionName}\n{loginCountName}{peakMonth}月审批流程最多，共处理{peakCount}个流程审批");
        // 信息部：沟通+群+最晚+登录+系统建设
        P8_METRIC_TEMPLATES.put("信息部", "与{interactNum}个伙伴沟通了业务，加入了{groupNum}个群，处理了{msgNum}次会话\n{latestDate} {latestTime}，{latestActionName}\n{loginCountName}建设{systemNum}个核心项目，推动了{iterationNum}次版本更新");
    }

    // 候选寄语分组 (1229版 20组 - 顺序经业务优化)
    public static final List<List<String>> WISH_GROUPS = Arrays.asList(
            Arrays.asList("前方有光，续写华章", "步履坚定，稳步前行", "心怀梦想，未来可期"),
            Arrays.asList("新程之上，再创佳绩", "直面挑战，勇敢前行", "携手并肩，奔赴高峰"),
            Arrays.asList("所愿皆得，梦想成真", "坚守初心，成就非凡", "怀揣热爱，奔赴山海"),
            Arrays.asList("付出皆有，满满回报", "汗水浇灌，绽放繁花", "无畏未知，勇往直前"),
            Arrays.asList("新点新光，一帆风顺", "持续精进，未来可期", "蓄力生长，绽放精彩"),
            Arrays.asList("活力满格，创意无限", "并肩同行，共创奇迹", "感恩相伴，共赴璀璨"),
            Arrays.asList("机遇在前，无限可能", "满怀希望，共迎新章", "不忘初心，砥砺前行"),
            Arrays.asList("步履不停，奔赴山海", "沉淀过往，积攒力量", "打破边界，解锁新篇"),
            Arrays.asList("深耕细作，静待花开", "心有方向，何惧路远", "时光不负，终有回甘"),
            Arrays.asList("风正帆悬，再启新程", "全力以赴，不负当下", "勇攀高峰，俯瞰山河"),
            Arrays.asList("胸有丘壑，眼底存光", "逐梦而行，不畏荆棘", "星光璀璨，终成所愿"),
            Arrays.asList("风雨同舟，并肩向前", "凝心聚力，势不可挡", "携手并进，共创辉煌"),
            Arrays.asList("心怀热爱，奔赴山海", "日复一日，步履铿锵", "厚积薄发，惊艳时光"),
            Arrays.asList("突破自我，超越过往", "直面挑战，不惧风浪", "焕然新生，未来可期"),
            Arrays.asList("点滴积累，稳步成长", "脚踏实地，默默耕耘", "精益求精，成就卓越"),
            Arrays.asList("光芒万丈，熠熠生辉", "探索未知，解锁新章", "新的起点，全新出发"),
            Arrays.asList("行稳致远，未来可期", "不忘初心，方得始终", "笃行不怠，步履铿锵"),
            Arrays.asList("光芒万丈，照亮四方", "聚沙成塔，星火燎原", "心怀微光，照亮前路"),
            Arrays.asList("同心致远，共创繁荣", "彼此成就，携手共进", "一路相伴，温暖同行"),
            Arrays.asList("璀璨夺目，熠熠生辉", "于平凡处，积蓄力量", "于不凡处，绽放光芒")
    );

    @Data
    public static class Persona {
        private String keyword;
        private String honors;
        private String wish;

        public Persona(String keyword, String honors, String wish) {
            this.keyword = keyword;
            this.honors = honors;
            this.wish = wish;
        }
    }

    // Role -> List<Persona>
    public static final Map<String, List<Persona>> ROLE_PERSONAS = new HashMap<>();

    static {
        // 前台关键词库 (1228版简化池)
        ROLE_PERSONAS.put("前台", createPersonas("前线", Arrays.asList("担当", "敬业", "匠心", "韧性", "热忱", "专注", "使命必达", "精益求精", "脚踏实地", "火力全开", "不忘初心", "攻坚", "破局", "探索", "锐意进取", "自我驱动", "厚积薄发", "乘风破浪", "突破", "超越", "创新", "开拓")));
        // 中后台、信息部关键词库（共用同一套词库）
        List<String> midBackItKws = Arrays.asList("共进", "协同", "聚力", "价值创造", "突破", "超越", "创新", "开拓", "攻坚", "高效", "担当", "敬业", "匠心", "韧性", "热忱", "专注", "使命必达", "精益求精", "脚踏实地", "火力全开", "不忘初心", "奔赴", "笃行", "深耕");
        ROLE_PERSONAS.put("中台", createPersonas("中台", midBackItKws));
        ROLE_PERSONAS.put("后台", createPersonas("后台", midBackItKws));
        ROLE_PERSONAS.put("信息部", createPersonas("信息部", midBackItKws));
        // 经营班子 (原有文案)
        ROLE_PERSONAS.put("经营班子", Arrays.asList(
                new Persona("笃行者", "战略落地官、合规守护神", "2025，致敬您脚踏实地的坚守。明年，继续以笃行致远，共筑稳健根基！"),
                new Persona("破局者", "市场开拓者、效率革新家", "2025，感谢您以远见突破发展瓶颈。2026，同心致远，共启全新篇章！")
        ));
    }

    private static List<Persona> createPersonas(String roleName, List<String> keywords) {
        List<Persona> list = new ArrayList<>();
        for (String kw : keywords) {
            list.add(new Persona(kw, roleName + "先锋", "2025，感谢您以「" + kw + "」之心深耕职场。2026，期待共创輝煌！"));
        }
        return list;
    }
}
