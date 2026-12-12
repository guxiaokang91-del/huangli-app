package com.example.huangli.ui.i18n

/**
 * 黄历、干支、节气、星宿、十神、纳音、神煞与用事词条的英文对照词典。
 */
object EnDomainDictionaries {

    val STEMS: Map<String, String> = mapOf(
        "甲" to "Jia", "乙" to "Yi", "丙" to "Bing", "丁" to "Ding", "戊" to "Wu",
        "己" to "Ji", "庚" to "Geng", "辛" to "Xin", "壬" to "Ren", "癸" to "Gui",
    )

    val STEM_ELEMENTS: Map<String, String> = mapOf(
        "甲" to "Yang Wood", "乙" to "Yin Wood", "丙" to "Yang Fire", "丁" to "Yin Fire", "戊" to "Yang Earth",
        "己" to "Yin Earth", "庚" to "Yang Metal", "辛" to "Yin Metal", "壬" to "Yang Water", "癸" to "Yin Water",
    )

    val BRANCHES: Map<String, String> = mapOf(
        "子" to "Zi", "丑" to "Chou", "寅" to "Yin", "卯" to "Mao",
        "辰" to "Chen", "巳" to "Si", "午" to "Wu", "未" to "Wei",
        "申" to "Shen", "酉" to "You", "戌" to "Xu", "亥" to "Hai",
    )

    val BRANCH_ZODIACS: Map<String, String> = mapOf(
        "子" to "Rat", "丑" to "Ox", "寅" to "Tiger", "卯" to "Rabbit",
        "辰" to "Dragon", "巳" to "Snake", "午" to "Horse", "未" to "Goat",
        "申" to "Monkey", "酉" to "Rooster", "戌" to "Dog", "亥" to "Pig",
    )

    val ZODIACS: Map<String, String> = mapOf(
        "鼠" to "Rat", "牛" to "Ox", "虎" to "Tiger", "兔" to "Rabbit",
        "龙" to "Dragon", "蛇" to "Snake", "马" to "Horse", "羊" to "Goat",
        "猴" to "Monkey", "鸡" to "Rooster", "狗" to "Dog", "猪" to "Pig",
    )

    val FIVE_ELEMENTS: Map<String, String> = mapOf(
        "木" to "Wood", "火" to "Fire", "土" to "Earth", "金" to "Metal", "水" to "Water",
    )

    val DIRECTIONS: Map<String, String> = mapOf(
        "正东" to "East", "正南" to "South", "正西" to "West", "正北" to "North",
        "东北" to "Northeast", "东南" to "Southeast", "西北" to "Northwest", "西南" to "Southwest",
        "东方" to "East", "南方" to "South", "西方" to "West", "北方" to "North",
        "东" to "East", "南" to "South", "西" to "West", "北" to "North",
        "中宫" to "Center", "城市中心" to "City Center",
    )

    val CONSTELLATIONS: Map<String, String> = mapOf(
        "白羊座" to "Aries", "白羊" to "Aries",
        "金牛座" to " Taurus".trim(), "金牛" to "Taurus",
        "双子座" to "Gemini", "双子" to "Gemini",
        "巨蟹座" to "Cancer", "巨蟹" to "Cancer",
        "狮子座" to "Leo", "狮子" to "Leo",
        "处女座" to "Virgo", "处女" to "Virgo",
        "天秤座" to "Libra", "天秤" to "Libra",
        "天蝎座" to "Scorpio", "天蝎" to "Scorpio",
        "射手座" to "Sagittarius", "射手" to "Sagittarius",
        "摩羯座" to "Capricorn", "摩羯" to "Capricorn",
        "水瓶座" to "Aquarius", "水瓶" to "Aquarius",
        "双鱼座" to "Pisces", "双鱼" to "Pisces",
    )

    val SOLAR_TERMS: Map<String, String> = mapOf(
        "立春" to "Start of Spring", "雨水" to "Rain Water", "惊蛰" to "Awakening of Insects", "春分" to "Spring Equinox",
        "清明" to "Pure Brightness", "谷雨" to "Grain Rain", "立夏" to "Start of Summer", "小满" to "Grain Buds",
        "芒种" to "Grain in Ear", "夏至" to "Summer Solstice", "小暑" to "Minor Heat", "大暑" to "Major Heat",
        "立秋" to "Start of Autumn", "处暑" to "End of Heat", "白露" to "White Dew", "秋分" to "Autumn Equinox",
        "寒露" to "Cold Dew", "霜降" to "Frost's Descent", "立冬" to "Start of Winter", "小雪" to "Minor Snow",
        "大雪" to "Major Snow", "冬至" to "Winter Solstice", "小寒" to "Minor Cold", "大寒" to "Major Cold",
    )

    val SOLAR_TERMS_SHORT: Map<String, String> = mapOf(
        "立春" to "Spring", "雨水" to "Rain", "惊蛰" to "Insects", "春分" to "Vernal",
        "清明" to "Qingming", "谷雨" to "GrainRain", "立夏" to "Summer", "小满" to "GrainBud",
        "芒种" to "GrainEar", "夏至" to "Solstice", "小暑" to "MinHeat", "大暑" to "MajHeat",
        "立秋" to "Autumn", "处暑" to "EndHeat", "白露" to "WhiteDew", "秋分" to "Equinox",
        "寒露" to "ColdDew", "霜降" to "Frost", "立冬" to "Winter", "小雪" to "MinSnow",
        "大雪" to "MajSnow", "冬至" to "Solstice", "小寒" to "MinCold", "大寒" to "MajCold",
    )

    val STAR_MANSIONS: Map<String, String> = mapOf(
        "角" to "Jiao (Horn)", "亢" to "Kang (Neck)", "氐" to "Di (Root)", "房" to "Fang (Room)",
        "心" to "Xin (Heart)", "尾" to "Wei (Tail)", "箕" to "Ji (Basket)", "斗" to "Dou (Dipper)",
        "牛" to "Niu (Ox)", "女" to "Nu (Girl)", "虚" to "Xu (Void)", "危" to "Wei (Roof)",
        "室" to "Shi (Camp)", "壁" to "Bi (Wall)", "奎" to "Kui (Legs)", "娄" to "Lou (Bond)",
        "胃" to "Wei (Stomach)", "昴" to "Mao (Pleiades)", "毕" to "Bi (Net)", "觜" to "Zui (Beak)",
        "参" to "Shen (Orion)", "井" to "Jing (Well)", "鬼" to "Gui (Ghost)", "柳" to "Liu (Willow)",
        "星" to "Xing (Star)", "张" to "Zhang (Net)", "翼" to "Yi (Wings)", "轸" to "Zhen (Chariot)",
    )

    val TWELVE_DUTIES: Map<String, String> = mapOf(
        "建" to "Establish (Jian)", "除" to "Remove (Chu)", "满" to "Full (Man)", "平" to "Balance (Ping)",
        "定" to "Stable (Ding)", "执" to "Execute (Zhi)", "破" to "Break (Po)", "危" to "Danger (Wei)",
        "成" to "Success (Cheng)", "收" to "Harvest (Shou)", "开" to "Open (Kai)", "闭" to "Close (Bi)",
    )

    val TWELVE_DEITIES: Map<String, String> = mapOf(
        "青龙" to "Azure Dragon", "明堂" to "Bright Hall", "天刑" to "Heavenly Penalty", "朱雀" to "Vermilion Bird",
        "金匮" to "Golden Coffer", "天德" to "Heavenly Virtue", "白虎" to "White Tiger", "玉堂" to "Jade Hall",
        "天牢" to "Heavenly Prison", "玄武" to "Black Tortoise", "司命" to "Life Star", "勾陈" to "Gouchen",
    )

    val LIU_YAO: Map<String, String> = mapOf(
        "先胜" to "Sensho (Morning Good)", "友引" to "Tomobiki (Draw Friends)", "先负" to "Senbu (Afternoon Good)",
        "佛灭" to "Butsumetsu (Quiet Rest)", "大安" to "Taian (Great Peace)", "赤口" to "Shakko (Caution Words)",
    )

    val MOON_PHASES: Map<String, String> = mapOf(
        "朔" to "New Moon", "既朔" to "Waxing Crescent", "蛾眉新" to "Young Crescent", "蛾眉新月" to "Young Crescent",
        "蛾眉" to "Waxing Crescent", "夕" to "Evening Crescent", "夕月" to "Evening Crescent",
        "上弦" to "First Quarter", "九夜" to "Waxing Gibbous", "宵" to "Waxing Gibbous",
        "渐盈凸" to "Waxing Gibbous", "渐盈凸月" to "Waxing Gibbous", "小望" to "Near Full Moon",
        "望" to "Full Moon", "既望" to "Waning Gibbous", "立待" to "Post-Full Moon", "立待月" to "Post-Full Moon",
        "居待" to "Waning Gibbous", "居待月" to "Waning Gibbous", "寝待" to "Late Gibbous", "寝待月" to "Late Gibbous",
        "更待" to "Late-Night Moon", "更待月" to "Late-Night Moon", "渐亏凸" to "Waning Gibbous", "渐亏凸月" to "Waning Gibbous",
        "下弦" to "Last Quarter", "有明" to "Daybreak Moon", "有明月" to "Daybreak Moon",
        "蛾眉残" to "Waning Crescent", "蛾眉残月" to "Waning Crescent", "残" to "Waning Crescent", "残月" to "Waning Crescent",
        "晓" to "Dawn Crescent", "晦" to "Dark Moon",
    )

    val TEN_GODS: Map<String, String> = mapOf(
        "比肩" to "Friend",
        "劫财" to "Rob Wealth",
        "食神" to "Eating God",
        "伤官" to "Hurting Off.",
        "偏财" to "Ind. Wealth",
        "正财" to "Direct Wealth",
        "七杀" to "7 Killings",
        "偏官" to "7 Killings",
        "正官" to "Direct Officer",
        "偏印" to "Ind. Resource",
        "枭神" to "Ind. Resource",
        "正印" to "Direct Resource",
        "元男" to "Male Self",
        "元女" to "Female Self",
    )

    val TEN_GODS_SHORT: Map<String, String> = mapOf(
        "比肩" to "Friend", "劫财" to "RobW", "食神" to "Eating", "伤官" to "HurtO",
        "偏财" to "IndW", "正财" to "DirW", "七杀" to "7Kill", "偏官" to "7Kill",
        "正官" to "DirO", "偏印" to "IndR", "枭神" to "IndR", "正印" to "DirR",
        "元男" to "Self", "元女" to "Self",
        "比" to "Frd", "劫" to "Rob", "食" to "Eat", "伤" to "Hrt",
        "财" to "DW", "才" to "IW", "官" to "DO", "杀" to "7K",
        "印" to "DR", "枭" to "IR", "元" to "Self",
    )

    val NA_YIN: Map<String, String> = mapOf(
        "海中金" to "Sea Metal", "炉中火" to "Furnace Fire", "大林木" to "Forest Wood",
        "路旁土" to "Roadside Earth", "剑锋金" to "Sword-Edge Metal", "山头火" to "Hilltop Fire",
        "涧下水" to "Stream Water", "城头土" to "City-Wall Earth", "白蜡金" to "White-Wax Metal",
        "杨柳木" to "Willow Wood", "泉中水" to "Spring Water", "屋上土" to "Rooftop Earth",
        "霹雳火" to "Thunderbolt Fire", "松柏木" to "Pine-Cypress Wood", "长流水" to "Flowing-River Water",
        "沙中金" to "Sand Metal", "山下火" to "Foothill Fire", "平地木" to "Flatland Wood",
        "壁上土" to "Wall Earth", "金箔金" to "Gold-Foil Metal", "覆灯火" to "Lamp Fire",
        "天河水" to "Milky-Way Water", "大驿土" to "Post-Road Earth", "钗钏金" to "Hairpin Metal",
        "桑拓木" to "Mulberry Wood", "桑柘木" to "Mulberry Wood", "大溪水" to "Great-Brook Water",
        "沙中土" to "Sand Earth", "天上火" to "Heavenly Fire", "石榴木" to "Pomegranate Wood",
        "大海水" to "Ocean Water",
    )

    val YIJI_TERMS: Map<String, String> = mapOf(
        "祭祀" to "Ancestral Worship", "祈福" to "Prayer", "求嗣" to "Pray for Offspring", "开光" to "Consecration",
        "塑绘" to "Statue Painting", "斋醮" to "Taoist/Buddhist Rite", "齐醮" to "Taoist/Buddhist Rite",
        "沐浴" to "Bathing & Cleansing", "酬神" to "Thanking Deities", "造庙" to "Temple Building",
        "祀灶" to "Kitchen God Rite", "焚香" to "Burning Incense", "谢土" to "Earth Thanksgiving",
        "出火" to "Moving Altar", "普渡" to "Universal Salvation Rite",
        "嫁娶" to "Wedding", "结婚姻" to "Wedding", "订盟" to "Engagement", "订婚" to "Engagement",
        "纳采" to "Betrothal Proposal", "问名" to "Exchanging Names", "纳婿" to "Marrying-in Groom",
        "归宁" to "Bride's Home Visit", "安床" to "Setting Bed", "合帐" to "Hanging Bed Curtains",
        "冠笄" to "Coming-of-Age Rite", "进人口" to "Adding Household Member", "分居" to "Splitting Household",
        "裁衣" to "Tailoring Clothes", "挽面" to "Facial Threading", "开容" to "Grooming", "整容" to "Grooming",
        "入宅" to "Moving In", "移徙" to "Relocation", "搬移" to "Relocation", "安香" to "Installing Shrine",
        "安门" to "Installing Door", "修门" to "Repairing Door", "修造" to "Renovation",
        "动土" to "Groundbreaking", "兴造动土" to "Groundbreaking", "起基" to "Laying Foundation",
        "起基动土" to "Foundation Work", "定磉" to "Setting Pillar Stones", "竖柱" to "Erecting Pillars",
        "上梁" to "Beam Raising", "作梁" to "Making Beams", "伐木做梁" to "Timber & Beams",
        "盖屋" to "Roofing", "合脊" to "Closing Roof Ridge", "盖屋合脊" to "Roof Completion",
        "架马" to "Scaffolding", "开柱眼" to "Mortising Pillars", "穿屏扇架" to "Installing Partitions",
        "作灶" to "Building Stove", "解除" to "Cleansing & Removal", "扫舍" to "House Cleaning",
        "扫舍宇" to "House Cleaning", "拆卸" to "Dismantling", "破屋" to "Demolishing House",
        "坏垣" to "Demolishing Wall", "破屋坏垣" to "Demolition", "补垣" to "Mending Walls",
        "修饰垣墙" to "Wall Refinishing", "修饰墙垣" to "Wall Refinishing", "塞穴" to "Sealing Holes",
        "平治道涂" to "Paving Roads", "开池" to "Digging Pond", "掘井" to "Digging Well",
        "开渠穿井" to "Channels & Wells", "开井开池" to "Wells & Ponds", "开渠" to "Digging Canal",
        "筑堤" to "Building Embankment", "放水" to "Releasing Water", "作陂放水" to "Irrigation Work",
        "造桥" to "Bridge Building", "造屋" to "House Building", "造仓" to "Granary Building",
        "造仓库" to "Warehouse Building", "开厕" to "Building Restroom", "作厕" to "Building Restroom",
        "造畜稠" to "Building Barn", "修仓库" to "Repairing Storage",
        "开市" to "Grand Opening", "挂匾" to "Hanging Signboard", "立券" to "Signing Contracts", "立券交易" to "Contracts & Trading",
        "交易" to "Trading & Deals", "纳财" to "Collecting Wealth", "求财" to "Seeking Wealth",
        "开仓" to "Opening Granary", "出货财" to "Shipping Goods", "置产" to "Buying Property",
        "买车" to "Buying Vehicle", "雇佣" to "Hiring Staff", "安机械" to "Installing Machinery", "安机" to "Installing Machinery",
        "出行" to "Travel", "远行" to "Long Travel", "远迁" to "Long-Distance Move", "赴任" to "Taking Office",
        "会亲友" to "Visiting Loved Ones", "会友" to "Meeting Friends", "见贵" to "Meeting Mentors",
        "入学" to "Starting School", "习艺" to "Learning Craft", "理发" to "Haircut", "剃头" to "Haircut",
        "整手足甲" to "Trimming Nails", "乘船" to "Boating", "渡水" to "Crossing Water",
        "词讼" to "Litigation", "求医疗病" to "Medical Care", "求医" to "Seeking Doctor", "治病" to "Medical Treatment",
        "针灸" to "Acupuncture", "探病" to "Visiting Sick",
        "栽种" to "Planting", "牧养" to "Herding", "纳畜" to "Acquiring Livestock", "教牛马" to "Training Livestock",
        "伐木" to "Logging", "捕捉" to "Catching", "畋猎" to "Hunting", "取渔" to "Fishing",
        "结网" to "Net Making", "割蜜" to "Harvesting Honey", "酝酿" to "Brewing", "作染" to "Dyeing",
        "经络" to "Weaving Warp", "鼓铸" to "Smelting & Casting", "雕刻" to "Carving",
        "造车器" to "Making Vehicles", "造船" to "Boat Building", "安碓磑" to "Installing Mill", "安碓硙" to "Installing Mill",
        "断蚁" to "Pest Control", "归岫" to "Returning to Retreat",
        "破土" to "Grave Groundbreaking", "安葬" to "Burial", "启钻" to "Exhumation & Reburial", "启攒" to "Exhumation & Reburial",
        "修坟" to "Tomb Repair", "立碑" to "Erecting Headstone", "开生坟" to "Pre-building Tomb",
        "合寿木" to "Making Coffin", "入殓" to "Placing in Coffin", "移柩" to "Moving Coffin",
        "行丧" to "Funeral Procession", "成服" to "Putting on Mourning", "除服" to "Ending Mourning",
        "诸事不宜" to "Avoid Major Matters", "馀事勿取" to "Avoid Other Matters", "余事勿取" to "Avoid Other Matters",
        "无" to "None",
    )

    val SHENSHA_NAMES: Map<String, String> = mapOf(
        "天乙贵人" to "Heavenly Nobleman", "太极贵人" to "Taiji Nobleman",
        "天德贵人" to "Heavenly Virtue", "天德" to "Heavenly Virtue", "天德合" to "Heavenly Virtue Combine",
        "月德贵人" to "Monthly Virtue", "月德" to "Monthly Virtue", "月德合" to "Monthly Virtue Combine",
        "文昌贵人" to "Academic Star", "文昌" to "Academic Star",
        "国印贵人" to "State Seal Star", "福星贵人" to "Fortune Star", "三奇贵人" to "Three Wonders",
        "德秀贵人" to "Virtue & Grace", "天厨贵人" to "Heavenly Kitchen", "天官贵人" to "Heavenly Official",
        "禄神" to "Prosperity Star (Lu)", "暗禄" to "Hidden Prosperity",
        "驿马" to "Traveling Horse", "华盖" to "Canopy Star", "将星" to "General Star",
        "金舆" to "Golden Carriage", "天医" to "Heavenly Doctor", "词馆" to "Literary Hall", "学堂" to "Academy Star",
        "红鸾" to "Red Phoenix", "天喜" to "Heavenly Joy", "桃花" to "Peach Blossom", "咸池" to "Peach Blossom",
        "红艳" to "Romantic Charm", "天赦" to "Heavenly Pardon",
        "羊刃" to "Yang Blade", "飞刃" to "Flying Blade", "血刃" to "Blood Blade", "流霞" to "Flowing Mist",
        "劫煞" to "Robbery Sha", "灾煞" to "Calamity Sha", "亡神" to "Lost Spirit",
        "孤辰" to "Solitary Star", "寡宿" to "Widow Star", "勾绞煞" to "Hook & Snare",
        "元辰" to "Discord Star", "大耗" to "Major Loss", "小耗" to "Minor Loss",
        "白虎" to "White Tiger", "丧门" to "Mourning Gate", "吊客" to "Condolence Visitor",
        "五鬼" to "Five Ghosts", "官符" to "Legal Dispute Star", "天罗" to "Heavenly Net", "地网" to "Earthly Snare",
        "阴差阳错" to "Yin-Yang Misstep", "十恶大败" to "Ten Great Defeats", "魁罡" to "Kui Gang",
        "金神" to "Metal Spirit", "日德" to "Day Virtue", "孤鸾" to "Lone Phoenix", "九丑" to "Nine Cautions",
        "童子煞" to "Attendant Spirit", "空亡" to "Void (Kong Wang)",
        // Daily / Hourly spirits
        "月恩" to "Monthly Grace", "四相" to "Four Seasonal Allies", "时德" to "Hourly Virtue",
        "民日" to "People's Day", "三合" to "Triple Harmony", "六合" to "Six Harmony",
        "临日" to "Arrival Blessing", "时阴" to "Hourly Yin", "鸣吠" to "Barking Guard", "鸣吠对" to "Barking Pair",
        "宝光" to "Precious Light", "圣心" to "Sacred Heart", "益后" to "Posterity Blessing", "续世" to "Lineage Continuity",
        "母仓" to "Mother Granary", "五富" to "Five Wealths", "五合" to "Five Harmonies", "普护" to "Universal Protection",
        "福生" to "Fortune Rising", "青龙" to "Azure Dragon", "明堂" to "Bright Hall", "金匮" to "Golden Coffer",
        "玉堂" to "Jade Hall", "司命" to "Life Star", "金堂" to "Golden Hall", "吉期" to "Auspicious Moment",
        "要安" to "Peace & Safety", "玉宇" to "Jade Pavilion", "敬安" to "Reverent Peace", "天愿" to "Heavenly Wish",
        "守日" to "Guardian Day", "相日" to "Support Day", "王日" to "Sovereign Day", "官日" to "Official Day",
        "不将" to "Unclashed Harmony", "阳德" to "Yang Virtue", "阴德" to "Hidden Virtue", "解神" to "Relief Spirit",
        "天巫" to "Heavenly Healer", "福德" to "Blessed Virtue", "天后" to "Heavenly Empress",
        "月破" to "Month Breaker", "大败" to "Great Depletion", "咸池" to "Peach Pool", "天贼" to "Heavenly Thief",
        "月煞" to "Monthly Sha", "月虚" to "Monthly Void", "血支" to "Blood Caution", "天火" to "Heavenly Fire",
        "地火" to "Earthly Fire", "四废" to "Four Exhaustions", "四忌" to "Four Taboos", "四穷" to "Four Depletions",
        "五虚" to "Five Voids", "五离" to "Five Separations", "八专" to "Eight Monopolies", "厌对" to "Opposing Aversion",
        "招摇" to "Restless Sway", "月厌" to "Monthly Aversion", "往亡" to "Travel Caution", "重日" to "Double Day",
        "复日" to "Repeat Day", "土符" to "Earth Talisman", "死神" to "Stagnation Sha", "死气" to "Stagnant Qi",
        "游祸" to "Wandering Trouble", "五墓" to "Five Tombs", "归忌" to "Homecoming Caution",
        "天吏" to "Stern Envoy", "致死" to "Severe Stagnation", "朱雀" to "Vermilion Bird",
        "天刑" to "Heavenly Penalty", "天牢" to "Heavenly Prison", "玄武" to "Black Tortoise", "勾陈" to "Gouchen",
        "天恩" to "Heavenly Grace", "除神" to "Cleansing Spirit", "月空" to "Monthly Void Blessing",
        "生气" to "Vital Qi", "六仪" to "Six Ceremonies", "天马" to "Heavenly Steed",
        "时阳" to "Hourly Yang", "天仓" to "Heavenly Granary", "天符" to "Heavenly Talisman",
        "阴神" to "Yin Spirit", "解除" to "Cleansing Relief", "河魁" to "River Chief",
        "月建" to "Month Pillar Star", "大时" to "Major Hour Caution", "九坎" to "Nine Pitfalls",
        "九焦" to "Nine Scorches", "天罡" to "Dipper Gang", "月害" to "Monthly Harm",
        "元武" to "Black Tortoise", "小时" to "Minor Hour Caution", "九空" to "Nine Voids",
        "四击" to "Four Strikes", "大煞" to "Major Sha", "血忌" to "Blood Taboo",
        "土府" to "Earth Mansion", "月刑" to "Monthly Punishment", "触水龙" to "Water-Dragon Caution",
        "地囊" to "Earth Pocket", "八风" to "Eight Winds", "阴错" to "Yin Misstep",
        "四耗" to "Four Depletions", "阳错" to "Yang Misstep", "小会" to "Minor Convergence",
        "大会" to "Major Convergence", "八龙" to "Eight Dragons", "七鸟" to "Seven Birds",
        "九虎" to "Nine Tigers", "六蛇" to "Six Serpents", "天狗" to "Heavenly Hound",
        "行狠" to "Fierce Transit", "了戾" to "Discord Sha", "岁薄" to "Thin Year Qi",
        "逐阵" to "Array Sha", "三丧" to "Triple Mourning Caution", "三阴" to "Triple Yin",
        "阴道冲阳" to "Yin-Yang Clash", "阴位" to "Yin Position", "阴阳交破" to "Yin-Yang Cross Break",
        "阴阳俱错" to "Dual Yin-Yang Misstep", "阴阳击冲" to "Yin-Yang Strike", "鬼哭" to "Wailing Caution",
        "单阴" to "Lone Yin", "绝阴" to "Extreme Yin", "纯阳" to "Pure Yang",
        "阳错阴冲" to "Yang-Yin Clash", "七符" to "Seven Talismans", "成日" to "Success Day",
        "孤阳" to "Solitary Yang", "绝阳" to "Extreme Yang", "纯阴" to "Pure Yin",
        "大退" to "Major Retreat", "四离" to "Four Seasonal Separations", "阳破阴冲" to "Yang-Break Clash",
    )

    val EVENT_HEADLINES: Map<String, String> = mapOf(
        "钱财有起伏，守财要留心" to "Finances may fluctuate — focus on preserving capital",
        "工作与职位变化较多，先稳住节奏" to "Frequent work or role shifts — steady your pace first",
        "感情机会不稳，先看清关系" to "Romantic prospects fluctuate — clarify the relationship first",
        "关系容易有变化，相处要多用心" to "Relationship dynamics may shift — communicate with extra care",
        "赚钱有压力，机会要分清" to "Financial pressure is present — vet opportunities carefully",
        "职责压力偏重，晋升机会要谨慎看" to "Heavy responsibility load — evaluate promotion prospects prudently",
        "有感情线索，但未必合适" to "Romantic signals appear, though compatibility needs scrutiny",
        "关系推进有阻力，别急着定下来" to "Friction in advancing commitment — avoid rushing decisions",
        "赚钱机会较明显，也有承接条件" to "Clear earning opportunities backed by solid chart support",
        "职位发展机会较明显，也有承接条件" to "Clear career advancement window with strong capacity to deliver",
        "感情机会较明显，相处条件也较好" to "Promising romantic window with supportive harmony conditions",
        "关系推进条件较好，可以多了解彼此" to "Favorable conditions for deepening relationship commitment",
        "钱财上的事较多，机会和压力要分开看" to "High financial activity — weigh opportunities separately from risks",
        "工作与职责被明显带动，机会和压力要分开看" to "Heightened career momentum — separate growth opportunities from workload",
        "感情机会较多，还要看是否合适" to "Active social & romantic signals — focus on true compatibility",
        "关系到了需要认真对待的阶段" to "Relationship matters reach a stage requiring thoughtful attention",
        "赚钱条件有支持，但机会还不突出" to "Underlying financial foundation is supportive, though triggers are mild",
        "工作环境有支持，职位机会还不突出" to "Supportive work environment, though major role shifts are not yet prominent",
        "相处条件有支持，感情机会还不突出" to "Good interpersonal harmony, though new romantic triggers are modest",
        "相处条件较好，推进信号还不突出" to "Steady relationship harmony without urgent transition signals",
        "财运暂时没有特别突出的变化" to "Wealth trend remains steady without dramatic swings",
        "官运暂时没有特别突出的变化" to "Career trend remains steady without dramatic shifts",
        "桃花暂时没有特别突出的变化" to "Romance trend remains calm without prominent new triggers",
        "婚恋暂时没有特别突出的变化" to "Marriage & relationship trend remains steady",
    )

    val EVENT_RULE_TEXTS: Map<String, String> = mapOf(
        "命盘里有财星，钱财这件事有线索，但不能只凭财星出现就说能赚到钱。" to "Wealth stars appear in the chart, activating financial themes, though presence alone does not guarantee profit.",
        "命盘里有官杀，工作职责或职位变化有线索，但不能只凭官杀出现就说会升职。" to "Officer/Seven-Killings stars appear, pointing to responsibility or role shifts rather than automatic promotion.",
        "命盘里有配偶星，感情这件事有线索，但不能据此认定已经有对象。" to "Spouse stars appear in the chart, indicating relationship cues without implying an established partner on its own.",
        "财星出现在天干，钱财方面的线索比较明显，最终能否留住钱还要看压力。" to "Wealth stars show on the Heavenly Stems, making financial activity visible; retention still depends on overall balance.",
        "官杀出现在天干，职位、考核或责任方面的事情更容易显现，是否有利还要看日主能否承担。" to "Officer stars appear on the Stems, bringing visible duties, evaluations, or authority matters.",
        "配偶星出现在天干，感情方面的线索比较明显，还不能直接当成婚事。" to "Spouse stars show on the Stems, bringing noticeable relationship interactions, though not automatically marriage.",
        "财星在地支藏干里也有根，钱财方面不是只有表面线索。" to "Wealth stars are rooted in the Hidden Stems, giving substance beyond surface opportunities.",
        "官杀在地支藏干里有根，工作责任或规则压力不是只有表面线索。" to "Officer stars are rooted in the Earthly Branches, indicating substantive responsibilities or institutional structure.",
        "配偶星在地支藏干里有根，感情线索不只停留在表面。" to "Spouse stars hold roots in the Earthly Branches, giving deeper grounding to relationship matters.",
        "钱财方面有有利条件，赚钱机会比较值得留意。" to "Favorable chart alignment supports wealth — practical earning opportunities are worth pursuing.",
        "官杀五行得到当前喜用支持，职位发展或承担责任的条件较有利。" to "Officer elements align with your favorable gods, supporting career growth and leadership responsibility.",
        "感情方面有有利条件，进一步相处值得留意。" to "Favorable elements support relationship harmony — worth investing time in getting to know each other.",
        "钱财上的机会可能同时带来负担，事情多不等于收益好。" to "Financial activity may carry extra burden; busy cashflow does not automatically mean net gain.",
        "官杀五行处在当前偏忌位置，工作责任增多时也容易形成压力。" to "Officer elements lean unfavorable right now, so added duties may feel like heavier pressure.",
        "感情方面还有压力，出现机会不代表彼此合适。" to "Underlying tension remains in relationship stars; new encounters still require patience and discernment.",
        "日主有能力承担官杀带来的职责，职位机会出现时较容易接得住。" to "Your Day Master is well-supported to handle Officer responsibilities when career opportunities arise.",
        "官杀被引动，但日主承压条件不足，更像任务、考核或上级压力，不能直接当成升职。" to "Officer stars are activated while Day Master support is light — more likely workload, KPIs, or management pressure than effortless promotion.",
        "官杀与印星形成相生线索，资历、学习、证书、制度支持或贵人帮助更可能转成职位助力。" to "Officer-to-Resource flow is active: credentials, learning, institutional backing, or mentors can translate into career progress.",
        "食伤制杀，代表可以用专业能力、成果和解决问题的方式化解工作压力。" to "Output stars balance Seven Killings: practical expertise, execution, and problem-solving turn pressure into results.",
        "伤官与正官同时被引动，容易与规则、流程或上级意见发生摩擦，不等于一定失业。" to "Hurting Officer meets Direct Officer: watch for friction with rules, processes, or supervisors; communicate tactfully.",
        "命盘有承接赚钱机会的条件，但有机会和真正赚到钱还要分开看。" to "Your chart has the strength to carry financial opportunities, though execution still determines real returns.",
        "赚钱机会背后的负担偏重，容易有机会也有压力，不能只看有没有钱进来。" to "Financial opportunities come with heavy overhead or effort; watch net retention rather than gross inflow.",
        "原本在钱财上比较吃力，当前命盘多了补充支持，承接机会的条件有所改善。" to "Resource and Peer support strengthen your capacity to handle financial opportunities better than baseline.",
        "更值得留意靠能力和产出带来的赚钱机会，命盘也有承接这些机会的条件。" to "Output-generates-Wealth is active: skills, creativity, and value delivery are your strongest income channels.",
        "赚钱时可能遇到竞争或分利，不能只看赚了多少，还要看最后留下多少。" to "Peer rivalry is active: watch for competition, profit-sharing, or unplanned expenses eroding gains.",
        "代表伴侣关系的日支，对当前命盘较有利，相处和维持关系有一定支持。" to "The Spouse Palace (Day Branch) plays a supportive role, aiding mutual understanding and steady companionship.",
        "代表伴侣关系的日支，对当前命盘也有压力，相处是否舒服比推进得快更重要。" to "The Spouse Palace carries some tension; comfortable daily communication matters more than rushing milestones.",
        "代表伴侣关系的日支被合，关系有被推动的迹象，但不能直接说会结婚。" to "Combination on the Spouse Palace brings relationship momentum, though marriage still depends on real-world readiness.",
        "代表伴侣关系的日支被合，感情有进一步接触的迹象，还要看双方是否合适。" to "Combination on the Spouse Palace signals closer interaction; take time to verify mutual fit.",
        "代表伴侣关系的日支受到冲、刑、害或破，相处方式可能需要调整；这不等于会分手或离婚。" to "Clash or friction touches the Spouse Palace, calling for patience and adjustment in how you relate — not an automatic breakup.",
        "有桃花线索，但认识人、产生好感与走进婚姻是两回事。" to "Peach Blossom stars bring social attraction, though meeting someone and building a marriage are distinct steps.",
        "有桃花线索，认识人和产生好感的机会值得留意，但还不能认定是合适对象。" to "Peach Blossom stars boost social and romantic encounters; observe character before committing.",
        "不只是有接触机会，相处条件也有支持，可以多了解彼此。" to "Both social encounters and supportive harmony are present — a good window to get to know each other.",
        "感情机会里也夹着不利条件，热闹或心动未必适合长久相处。" to "Excitement comes mixed with friction; fleeting chemistry may not equal long-term compatibility.",
        "桃花线索有多处，或同时伴侣关系受到干扰，感情容易掺杂牵扯，先把关系弄清楚。" to "Multiple romance triggers or palace interference appear — keep boundaries clear and avoid tangled situations.",
        "当前有食伤带来的表达线索，社交和主动交流值得留意，但会聊天不等于关系就能稳定。" to "Output stars enhance expression and charm in social settings, though lasting stability still needs grounded trust.",
        "财星所在的柱发生了合，钱财方面有被带动的迹象，先看具体机会。" to "A combination involves a Wealth pillar, activating partnerships, deals, or financial movement.",
        "官杀所在的柱发生了合，职位、职责或合作关系有被带动的迹象。" to "A combination involves an Officer pillar, activating role collaboration, assignments, or organizational ties.",
        "配偶星所在的柱发生了合，感情方面有被带动的迹象，不直接代表关系定下来。" to "A combination involves a Spouse-star pillar, stirring romantic or interpersonal connection.",
        "财星所在的柱受到冲刑等干扰，钱财方面容易有变化，守财要多留心。" to "Clash or punishment affects a Wealth pillar — expect financial movement or expenses and budget prudently.",
        "官杀所在的柱受到冲刑等干扰，岗位、职责或与管理规则的关系容易变化。" to "Clash or punishment affects an Officer pillar — role scope, team structure, or reporting lines may shift.",
        "配偶星所在的柱受到冲刑等干扰，感情安排容易有变化，稳定性要多留心。" to "Clash or punishment affects a Spouse-star pillar — plans may shift, so prioritize calm communication.",
        "财库受到冲刑等影响，钱财安排可能有变化；不能一看到动财库就解释成发财。" to "A Wealth Vault branch is stirred, indicating asset reallocation or major cashflow movement rather than guaranteed windfall.",
        "钱财相关的干支出现重叠或对冲，事情可能有反复，不宜只看一时顺不顺。" to "Repeated or clashing Wealth stems/branches suggest back-and-forth progress — stay patient across fluctuations.",
        "官运相关的干支出现重叠或对冲，岗位、职责或考核方面容易反复。" to "Repeated or clashing Career stems/branches suggest iterative adjustments in duties or evaluations.",
        "感情相关的干支出现重叠或对冲，关系中的事情可能反复，需要耐心看清。" to "Repeated or clashing Relationship stems/branches point to back-and-forth emotions — patience brings clarity.",
        "与钱财有关的地支凑成三合或三会，钱财这件事被进一步带动，但不直接定好坏。" to "A Three-Harmony or Directional-Alliance forms around Wealth elements, amplifying financial themes.",
        "与官运有关的地支凑成三合或三会，工作与职位主题被进一步带动，但不直接等于升职。" to "A Three-Harmony or Alliance forms around Career elements, amplifying organizational and work themes.",
        "与感情有关的地支凑成三合或三会，关系这件事被进一步带动，但不直接定结果。" to "A Three-Harmony or Alliance forms around Relationship elements, bringing interpersonal matters to the foreground.",
        "更长一层的运势背景对钱财有支持，当前机会不是完全孤立的。" to "The broader Major Decade Luck supports finances, giving a steadier backdrop to current opportunities.",
        "更长一层的大运背景对工作与职位有支持，当前机会不是完全孤立的。" to "The broader Major Decade Luck supports career growth, reinforcing this period's momentum.",
        "更长一层的运势背景对感情有支持，当前相处条件也得到一些帮助。" to "The broader Major Decade Luck supports interpersonal harmony during this period.",
        "更长一层的运势背景仍有钱财压力，眼前出现机会也不能忽略这一点。" to "The broader Decade Luck still carries financial caution — stay disciplined even when short-term chances appear.",
        "更长一层的大运背景仍有工作压力，眼前有机会也要看能否承担。" to "The broader Decade Luck still carries workload pressure — pace yourself when taking on new commitments.",
        "更长一层的运势背景仍有感情压力，眼前出现机会也不代表问题已经消失。" to "The broader Decade Luck still asks for patience in relationships — address root communication habits.",
        "当前加入的大运、流年或流月带来了钱财线索，不只是重复看出生八字。" to "This specific Decade, Year, or Solar Month introduces fresh financial triggers beyond the natal baseline.",
        "当前加入的大运、流年或流月带来了官杀、印星或食伤线索，工作与职位主题被实际带动。" to "This Decade, Year, or Month actively triggers Career, Resource, or Output stars.",
        "当前加入的大运、流年或流月带来了感情线索，不只是重复看出生八字。" to "This Decade, Year, or Month introduces active romantic or interpersonal triggers.",
        "大运、流年和流月都带动了钱财这件事，这个月值得重点留意；能否获利仍要分开看。" to "Decade, Year, and Solar Month all converge on financial stars — a key timing window to watch closely.",
        "大运、流年和流月都带动了工作与职位，这个月是官运重点应期，机会和压力仍要分开看。" to "Decade, Year, and Solar Month all converge on career stars — a key professional window.",
        "大运、流年和流月都带动了感情这件事，这个月值得重点留意；不能因此断定一定结婚。" to "Decade, Year, and Solar Month all converge on relationship stars — a notable interpersonal window.",
    )


    val PHENOLOGIES: Map<String, String> = mapOf(
        "蚯蚓结" to "Earthworms curl underground", "麋角解" to "Elk shed their antlers", "水泉动" to "Spring waters stir beneath ice",
        "雁北乡" to "Wild geese head north", "鹊始巢" to "Magpies begin building nests", "雉始雊" to "Pheasants begin to call",
        "鸡始乳" to "Hens begin brooding chicks", "征鸟厉疾" to "Birds of prey fly swift and fierce", "水泽腹坚" to "Lakes and marshes freeze solid",
        "东风解冻" to "East wind thaws the frost", "蛰虫始振" to "Hibernating insects stir awake", "鱼陟负冰" to "Fish swim upward near melting ice",
        "獭祭鱼" to "Otters catch and array fish", "候雁北" to "Migrating geese fly northward", "草木萌动" to "Grass and trees sprout buds",
        "桃始华" to "Peach blossoms begin to bloom", "仓庚鸣" to "Orioles sing in the branches", "鹰化为鸠" to "Hawks give way to cooing doves",
        "玄鸟至" to "Swallows return from the south", "雷乃发声" to "Spring thunder begins to rumble", "始电" to "First lightning flashes across the sky",
        "桐始华" to "Paulownia trees burst into bloom", "田鼠化为鴽" to "Field mice retreat as quails appear", "虹始见" to "First rainbows appear after rain",
        "萍始生" to "Duckweed begins growing on ponds", "鸣鸠拂其羽" to "Cuckoos preen their feathers", "戴胜降于桑" to "Hoopoes alight on mulberry trees",
        "蝼蝈鸣" to "Tree frogs croak in the fields", "蚯蚓出" to "Earthworms emerge from warm soil", "王瓜生" to "Royal gourds begin climbing vines",
        "苦菜秀" to "Sowthistle flourishes in the wild", "靡草死" to "Shade-loving herbs wither in sun", "麦秋至" to "Winter wheat ripens for harvest",
        "螳螂生" to "Praying mantises hatch", "鵙始鸣" to "Shrikes begin calling in woods", "反舌无声" to "Mockingbirds fall silent",
        "鹿角解" to "Deer shed their antlers", "蜩始鸣" to "Cicadas begin chirping in trees", "半夏生" to "Pinellia herbs sprout in midsummer",
        "温风至" to "Warm summer breezes arrive", "蟋蟀居壁" to "Crickets shelter in shaded walls", "鹰始挚" to "Young hawks learn to hunt",
        "腐草为萤" to "Fireflies glow over damp grass", "土润溽暑" to "Soil turns humid in deep heat", "大雨行时" to "Timely summer downpours fall",
        "凉风至" to "Cool autumn breezes arrive", "白露降" to "Morning white dew forms", "寒蝉鸣" to "Autumn cicadas sing in cool air",
        "鹰乃祭鸟" to "Eagles hunt migrating birds", "天地始肃" to "Nature grows crisp and serene", "禾乃登" to "Grains ripen for autumn harvest",
        "鸿雁来" to "Wild geese arrive from the north", "玄鸟归" to "Swallows depart southward", "群鸟养羞" to "Birds store food for winter",
        "雷始收声" to "Thunder ceases for the season", "蛰虫坯户" to "Insects seal their burrows", "水始涸" to "Streams and ponds recede",
        "鸿雁来宾" to "Late flocks of geese arrive", "雀入大水为蛤" to "Sparrows vanish as clams abound", "菊有黄花" to "Chrysanthemums bloom golden",
        "豺乃祭兽" to "Jackals hunt for winter stores", "草木黄落" to "Leaves turn yellow and fall", "蛰虫咸俯" to "Insects enter winter dormancy",
        "水始冰" to "Water surfaces begin to ice over", "地始冻" to "The earth begins to freeze", "雉入大水为蜃" to "Pheasants hide as mirages shimmer",
        "虹藏不见" to "Rainbows vanish in winter air", "天气上升地气下降" to "Heavenly qi rises as earthly qi settles", "闭塞而成冬" to "All things quiet into deep winter",
        "鹖鴠不鸣" to "Night birds fall silent in cold", "虎始交" to "Tigers begin their mating season", "荔挺出" to "Chinese iris shoots emerge",
    )

    val MANSION_VERSE_PREFIX_EN: Map<String, String> = mapOf(
        "角星" to "Jiao (Horn Mansion): Favorable for building, study, and marriage; traditional texts advise avoiding burial.",
        "亢星" to "Kang (Neck Mansion): Classical verse advises caution for major construction, weddings, and burials.",
        "氐星" to "Di (Root Mansion): Classical verse advises postponing major construction, sailing, marriage, and burial.",
        "房星" to "Fang (Room Mansion): Highly auspicious star for building, property, marriage, and family prosperity.",
        "心星" to "Xin (Heart Mansion): Classical verse cautions against construction, litigation, marriage, and burial.",
        "尾星" to "Wei (Tail Mansion): Auspicious mansion favoring building, marriage harmony, and household wealth.",
        "箕星" to "Ji (Winnowing Basket): Auspicious star favoring renovation, agriculture, waterworks, and prosperity.",
        "斗星" to "Dou (Dipper Mansion): Auspicious star favoring construction, career advancement, and household harmony.",
        "牛星" to "Niu (Ox Mansion): Classical verse advises caution for construction, marriage, and opening canals.",
        "女星" to "Nu (Girl Mansion): Classical verse advises postponing construction, disputes, and waterworks.",
        "虚星" to "Xu (Emptiness Mansion): Classical verse advises quietness and avoiding major construction or waterworks.",
        "危星" to "Wei (Rooftop Mansion): Classical verse cautions against high-altitude construction and major ceremonies.",
        "室星" to "Shi (Encampment Mansion): Auspicious star favoring renovation, marriage, and thriving household fortune.",
        "壁星" to "Bi (Wall Mansion): Auspicious star favoring study, commerce, marriage, and steady accumulation.",
        "奎星" to "Kui (Legs Mansion): Mixed mansion — peaceful for household routines, cautious for burial and drainage.",
        "娄星" to "Lou (Bond Mansion): Auspicious star favoring building, teamwork, marriage, and prosperity.",
        "胃星" to "Wei (Stomach Mansion): Auspicious star favoring construction, marriage harmony, and career fortune.",
        "昴星" to "Mao (Hairy Head): Classical verse advises caution for marriage, construction, and opening waterways.",
        "毕星" to "Bi (Net Mansion): Auspicious star favoring property, harvest, waterworks, and marriage.",
        "觜星" to "Zui (Turtle Beak): Classical verse advises caution and avoiding major construction or burial.",
        "参星" to "Shen (Three Stars): Favorable for study, trade, and building; cautious for marriage and burial.",
        "井星" to "Jing (Well Mansion): Favorable for study, agriculture, and waterworks; cautious for burial.",
        "鬼星" to "Gui (Ghost Mansion): Classical verse cautions against residential construction and weddings.",
        "柳星" to "Liu (Willow Mansion): Classical verse advises restraint and avoiding construction or drainage work.",
        "星宿" to "Xing (Star Mansion): Favorable for building new rooms; cautious for burial and waterworks.",
        "张星" to "Zhang (Extended Net): Auspicious star favoring building, marriage harmony, and abundant stores.",
        "翼星" to "Yi (Wings Mansion): Classical verse advises postponing tall construction, marriage, and burial.",
        "轸星" to "Zhen (Chariot Mansion): Auspicious star favoring property, scholarly pursuits, marriage, and peace.",
    )

    val FESTIVALS_EN: Map<String, String> = mapOf(
        "春节" to "Lunar New Year", "元宵节" to "Lantern Festival", "龙头节" to "Dragon-Head Day",
        "端午节" to "Dragon Boat Festival", "七夕节" to "Qixi Festival", "中秋节" to "Mid-Autumn Festival",
        "重阳节" to "Double Ninth Festival", "腊八节" to "Laba Festival", "除夕" to "Lunar New Year's Eve",
        "小年" to "Little New Year", "中元节" to "Zhongyuan Festival", "下元节" to "Xiayuan Festival",
        "寒衣节" to "Winter Clothing Day", "上巳节" to "Shangsi Festival", "祭灶日" to "Kitchen God Day",
        "尾牙" to "Year-End Weiya", "财神节" to "God of Wealth Day", "人日" to "Humanity Day", "正月晦" to "First Month-End", "春社" to "Spring Earth-God Day", "秋社" to "Autumn Earth-God Day",
        "元旦节" to "New Year's Day", "元旦" to "New Year's Day", "情人节" to "Valentine's Day",
        "妇女节" to "Women's Day", "植树节" to "Arbor Day", "消费者权益日" to "Consumer Rights Day",
        "愚人节" to "April Fools' Day", "劳动节" to "Labor Day", "青年节" to "Youth Day",
        "儿童节" to "Children's Day", "建党节" to "CPC Founding Day", "建军节" to "PLA Day",
        "教师节" to "Teachers' Day", "国庆节" to "National Day", "万圣节前夜" to "Halloween Eve",
        "万圣节" to "Halloween", "平安夜" to "Christmas Eve", "圣诞节" to "Christmas Day",
        "母亲节" to "Mother's Day", "父亲节" to "Father's Day", "感恩节" to "Thanksgiving",
        // Taoist & Buddhist observances
        "明戊日" to "Ming-Wu Day", "暗戊日" to "An-Wu Taboo Day", "三会日" to "Three-Assembly Day",
        "三元日" to "Three-Primes Day", "八节日" to "Eight-Nodes Day", "五腊日" to "Five-La Day",
        "八会日" to "Eight-Convergence Day", "天赦日" to "Heavenly Pardon Day",
        "月斋" to "Monthly Fast", "朔望斋" to "New/Full-Moon Fast", "六斋日" to "Six-Fast Day",
        "十斋日" to "Ten-Fast Day", "观音斋" to "Guanyin Fast", "四天王巡行" to "Four Heavenly Kings Patrol",
        "斗降" to "Dipper Descent", "月朔" to "New Moon Fast", "月望" to "Full Moon Fast",
        "月晦" to "Month-End Fast", "雷斋日" to "Thunder Fast", "杨公忌" to "Yang Gong Taboo",
        "九毒日" to "Nine-Toxin Caution Day", "人神在阴" to "Spirit-in-Yin Caution", "司命奏事" to "Kitchen Deity Report",
        "万神都会" to "Assembly of Deities", "五虚忌" to "Five-Void Caution", "六耗忌" to "Six-Loss Caution",
        "上会日" to "Upper Assembly Day", "玉皇上帝诞" to "Jade Emperor's Birthday",
    )

    fun fetalGodEn(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return clean
        val locTokens = listOf(
            "厨灶" to "Kitchen & Stove", "房床" to "Bedroom & Bed", "仓库" to "Storehouse",
            "碓磨" to "Millstone", "大门" to "Main Gate", "门堂" to "Door & Hall",
            "户窗" to "Window & Door", "床仓" to "Bed & Storage", "厕户" to "Washroom & Door",
            "门房" to "Gatehouse", "灶炉" to "Stove & Hearth", "门碓" to "Gate & Pestle",
            "门床" to "Door & Bed", "门栖" to "Door & Roost", "门炉" to "Door & Hearth",
            "门厕" to "Door & Washroom", "门" to "Door", "碓" to "Mill", "磨" to "Grinder",
            "厕" to "Washroom", "炉" to "Hearth", "栖" to "Roost", "床" to "Bed", "房" to "Room",
            "仓" to "Storage", "灶" to "Stove", "厨" to "Kitchen", "堂" to "Hall", "户" to "Doorway", "窗" to "Window",
        )
        val parts = clean.split(Regex("\\s+"))
        val placeRaw = parts[0].removePrefix("占")
        var placeEn = placeRaw
        val matched = mutableListOf<String>()
        var idx = 0
        while (idx < placeRaw.length) {
            var hit: Pair<String, String>? = null
            for (pair in locTokens) {
                if (placeRaw.startsWith(pair.first, idx)) {
                    hit = pair
                    break
                }
            }
            if (hit != null) {
                if (hit.second !in matched) matched.add(hit.second)
                idx += hit.first.length
            } else {
                idx++
            }
        }
        if (matched.isNotEmpty()) placeEn = matched.joinToString(" & ")
        if (parts.size < 2) return placeEn
        val dirRaw = parts[1]
        val inOut = when {
            dirRaw.startsWith("房内") -> "Inside Room · "
            dirRaw.startsWith("外") -> "Outside "
            dirRaw.startsWith("内") -> "Inside "
            else -> ""
        }
        val dCore = dirRaw.removePrefix("房内").removePrefix("外").removePrefix("内")
        val dEn = if (dCore == "中") "Center" else (DIRECTIONS[dCore] ?: dCore)
        return "$placeEn ($inOut$dEn)"
    }

    fun dayLuEn(raw: String): String {
        val parts = raw.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.map { seg ->
            val m = Regex("""^([甲乙丙丁戊己庚辛壬癸子丑寅卯辰巳午未申酉戌亥,，]+)命(互禄|进禄)$""").matchEntire(seg.trim())
            if (m != null) {
                val p = m.groupValues[1].split(",", "，").filter { it.isNotBlank() }.joinToString(" & ") { pillarEn(it.trim()) }
                val kind = if (m.groupValues[2] == "互禄") "Mutual Lu" else "Advancing Lu"
                "$kind: $p"
            } else seg.trim()
        }
        return parts.joinToString(" · ")
    }

    fun seasonalPeriodEn(raw: String): String {
        val clean = raw.trim()
        if (clean == "无" || clean.isEmpty()) return "None"
        return clean.split("·").joinToString(" · ") { part ->
            val p = part.trim()
            val m1 = Regex("""^(初伏|中伏|末伏)第(\d+)天$""").matchEntire(p)
            val m2 = Regex("""^([一二三四五六七八九])九第(\d+)天$""").matchEntire(p)
            when {
                m1 != null -> {
                    val stage = when (m1.groupValues[1]) {
                        "初伏" -> "Early Dog Days"
                        "中伏" -> "Mid Dog Days"
                        else -> "Late Dog Days"
                    }
                    "$stage · Day ${m1.groupValues[2]}"
                }
                m2 != null -> {
                    val n = "一二三四五六七八九".indexOf(m2.groupValues[1][0]) + 1
                    "Nine-Cold #$n · Day ${m2.groupValues[2]}"
                }
                else -> p
            }
        }
    }

    fun mansionVerseEn(raw: String): String {
        val clean = raw.trim()
        if (clean.length >= 2) {
            MANSION_VERSE_PREFIX_EN[clean.substring(0, 2)]?.let { return it }
        }
        return clean
    }

    fun festivalEn(raw: String): String {
        val clean = raw.trim()
        FESTIVALS_EN[clean]?.let { return it }
        if (clean == "525心理健康节") return "Mental Health Day"
        if (clean.any(Char::isDigit)) return clean
        if (clean in setOf("谷日", "天日", "地日", "地腊", "宜戒", "天会", "地会", "人会", "日会", "月会")) return "Traditional Observance"
        if (clean.startsWith("星期") || clean.length <= 2) return clean
        return when {
            clean.contains("释迦") && (clean.contains("成道") || clean.contains("成佛")) -> "Buddha's Enlightenment Day"
            clean.contains("释迦") && clean.contains("涅槃") -> "Buddha's Nirvana Day"
            clean.contains("释迦") && clean.contains("诞") -> "Buddha's Birthday"
            clean.contains("观世音") || clean.contains("观音") -> "Guanyin Bodhisattva Day"
            clean.contains("地藏") -> "Ksitigarbha Bodhisattva Day"
            clean.contains("弥勒") -> "Maitreya Bodhisattva Day"
            clean.contains("药师") -> "Medicine Buddha Day"
            clean.contains("阿弥陀") -> "Amitabha Buddha Day"
            clean.contains("文殊") -> "Manjusri Bodhisattva Day"
            clean.contains("普贤") -> "Samantabhadra Bodhisattva Day"
            clean.contains("成道") || clean.contains("飞升") -> "Immortal Enlightenment Day"
            clean.contains("圣诞") || clean.endsWith("诞") || clean.contains("诞辰") || clean.contains("诞降") -> "Deity Commemoration Day"
            clean.contains("讳辰") -> "Sage Memorial Day"
            clean.contains("降神") || clean.contains("降世") -> "Celestial Descent Day"
            clean.contains("校") || clean.contains("考察") || clean.contains("朝元") || clean.contains("会事") || clean.contains("会合") -> "Celestial Inspection Day"
            clean.contains("宜戒") -> "Precepts & Mindfulness Day"
            clean.contains("交泰") || clean.contains("大轮") || clean.contains("神出") -> "Traditional Religious Observance"
            clean.contains("下降") || clean.contains("同降") || clean.endsWith("降") -> "Celestial Descent Day"
            clean.contains("巡天") || clean.contains("朝真") || clean.contains("奏") || clean.contains("校世人") -> "Celestial Inspection Day"
            clean.contains("腊") || clean.endsWith("之辰") -> "Traditional La Observance"
            clean.contains("纪念日") -> "Commemoration Day"
            clean.startsWith("世界") || clean.startsWith("国际") || clean.startsWith("全国") || clean.startsWith("中国") || clean.startsWith("全民") -> "Public Observance Day"
            clean.endsWith("情人节") || clean.endsWith("节") -> "Traditional Festival"
            clean.endsWith("斋") || clean.endsWith("忌") || clean.contains("交道") || clean.contains("祭灶") || clean.contains("出家") || clean.contains("圆寂") -> "Traditional Observance"
            clean in setOf("接神日", "隔开日", "谷日", "天日", "地日", "天灸日", "驱傩日", "女生节", "儿童预防接种宣传日") -> "Folk Observance Day"
            clean in setOf("天会", "地会", "人会", "日会", "月会", "星辰会", "五行会", "四时会", "举迁赏会", "庆生中会", "建生大会", "上元神会", "万神善会", "中会日", "下会日") -> "Eight-Convergence / Sacred Assembly"
            clean in setOf("佛吉祥日", "佛欢喜日", "佛涅槃日", "天地仓开日", "阴毒日", "地腊", "宜戒") -> "Traditional Religious Observance"
            clean.contains("公祭日") || clean.contains("解放日") || clean.contains("宪章日") || clean.contains("国际日") || clean.contains("慈善日") || clean.contains("青年日") -> "Public Commemoration Day"
            clean.endsWith("活动日") || clean.endsWith("宣传日") || clean.endsWith("教育日") || clean.endsWith("反思日") || clean.endsWith("保护日") || clean.endsWith("行动日") || clean.endsWith("服务日") || clean.endsWith("爱耳日") || clean.endsWith("爱肝日") || clean.endsWith("爱眼日") || clean.endsWith("爱牙日") || clean.endsWith("防灾减灾日") || clean.endsWith("疟疾日") || clean.endsWith("自闭症日") -> "Public Awareness Day"
            else -> clean
        }
    }

    fun pillarEn(ganzhi: String): String {
        val trimmed = ganzhi.trim()
        if (trimmed.length == 2) {
            val a = STEMS[trimmed.substring(0, 1)] ?: BRANCHES[trimmed.substring(0, 1)]
            val b = BRANCHES[trimmed.substring(1, 2)] ?: STEMS[trimmed.substring(1, 2)]
            if (a != null && b != null) return "$a-$b"
        }
        if (trimmed.length == 1) {
            STEMS[trimmed]?.let { return it }
            BRANCHES[trimmed]?.let { return it }
        }
        return trimmed
    }

    fun yijiEn(term: String): String {
        val clean = term.trim()
        YIJI_TERMS[clean]?.let { return it }
        for ((k, v) in YIJI_TERMS) {
            if (k.length >= 2 && clean.contains(k)) return v
        }
        return clean
    }

    fun yijiMeaningEn(term: String): String {
        val enName = yijiEn(term)
        return "\"$enName\" ($term) is one of the classical daily suitability categories recorded in traditional Chinese almanacs (Tongshu / Xieji Bianfang Shu). Historically used to align household, civil, commercial, or ceremonial activities with seasonal cycles; in modern life, treat it as a cultural reference alongside practical scheduling, weather, and preparation."
    }


    val SHENSHA_COMPACT_EN: Map<String, String> = mapOf(
        "天乙贵人" to "Nobleman", "太极贵人" to "Taiji Star",
        "天德贵人" to "H. Virtue", "天德" to "H. Virtue", "天德合" to "HV Combine",
        "月德贵人" to "M. Virtue", "月德" to "M. Virtue", "月德合" to "MV Combine",
        "文昌贵人" to "Academic", "文昌" to "Academic",
        "国印贵人" to "State Seal", "福星贵人" to "Fortune", "三奇贵人" to "3 Wonders",
        "德秀贵人" to "Virtue Star", "天厨贵人" to "H. Kitchen", "天官贵人" to "H. Official",
        "禄神" to "Prosperity", "暗禄" to "Hidden Lu",
        "驿马" to "Horse", "华盖" to "Canopy", "将星" to "General",
        "金舆" to "Carriage", "天医" to "H. Doctor", "词馆" to "Literary", "学堂" to "Academy",
        "红鸾" to "Red Phx", "天喜" to "H. Joy", "桃花" to "Peach", "咸池" to "Peach",
        "红艳" to "Charm", "天赦" to "H. Pardon",
        "羊刃" to "Yang Blade", "飞刃" to "Fly Blade", "血刃" to "Blood Blade", "流霞" to "Flow Mist",
        "劫煞" to "Robbery", "灾煞" to "Calamity", "亡神" to "Lost Spirit",
        "孤辰" to "Solitary", "寡宿" to "Widow", "勾绞煞" to "Hook/Snare",
        "元辰" to "Discord", "大耗" to "Major Loss", "小耗" to "Minor Loss",
        "白虎" to "White Tiger", "丧门" to "Mourning", "吊客" to "Condolence",
        "五鬼" to "Five Ghosts", "官符" to "Legal Star", "天罗" to "H. Net", "地网" to "E. Snare",
        "阴差阳错" to "Yin-Yang Err", "十恶大败" to "Great Defeat", "魁罡" to "Kui Gang",
        "金神" to "Metal Star", "日德" to "Day Virtue", "孤鸾" to "Lone Phx", "九丑" to "9 Cautions",
        "童子煞" to "Attendant", "空亡" to "Void",
    )

    fun shenshaCompactEn(name: String): String {
        val clean = name.trim()
        SHENSHA_COMPACT_EN[clean]?.let { return it }
        SHENSHA_NAMES[clean]?.let { return it }
        return clean
    }

    fun shenshaEn(name: String): String {
        val clean = name.trim()
        SHENSHA_NAMES[clean]?.let { return it }
        for ((k, v) in SHENSHA_NAMES) {
            if (k.length >= 2 && clean.contains(k)) return v
        }
        return clean
    }
}
