# 择吉日测试版 0.14.0

## 入口与测试顺序

1. 安装 app/build/outputs/apk/debug/app-debug.apk，进入底部“日历”，点击右上角“择吉日”。
2. 选择新居入宅、搬迁移徙、结婚嫁娶、开业开市、出行或签约立券。
3. 选择起止日期（最多366天），可快捷选30天、90天；时段支持全天、7—21时、9—18时，可仅看周末。
4. 点击“开始择日”，查看优先候选与备选。开启“显示资料不足及未入选的日期、时段”可查看排除原因。
5. 点击时间段，查看四柱、日时宜忌、黄黑道及逐条依据。时段可收藏，并在“我的择日收藏”恢复查看。
6. 有日历应用时，点击“添加到系统日历”，在系统日历中设置提醒并确认保存；App 不自行宣称已创建提醒。
7. 需要个人对照时，先在八字排盘页收藏真实出生信息，然后在择日页选择。最多支持两份命盘；可以开启“排除冲所选命盘年支、日支的时段”。

## 当前计算范围

- 日、时都明确宜目标事项，且时辰为黄道、未命中所选命盘年支或日支相冲时，列为优先候选。
- 某一层未列事项或时辰为黑道等情形列为备选；日、时两层均未列出事项，显示资料不足。
- 事项明确为忌、命中统括忌项，或用户开启的个人相冲排除命中时，显示不建议。
- 原局对照显示候选日、时天干的十神及地支六合、相冲、相害、相破、子卯相刑和自刑；未据六合直接判化。当前没有完整三刑成局、大运流年或喜用神综合个人择日评分。
- 择日四柱统一使用北京时间、精确节令、23点换八字日；早晚子时分别显示，节气交接时刻会拆段。晚子时或交节日与首页民用日资料存在口径差异，详情中有说明。
- 命盘关系对照只读取所选出生信息；查看候选排盘不会替换出生资料，也不会变更方向旺财提醒绑定的命盘。

## 自动检查

新增12项择日测试涵盖：日时宜忌冲突、未知事项、统括忌项例外、相冲排除、早晚子时、精确立春交接、时间裁剪、30天扫描、周末空结果、双人原局对照、非法输入与取消扫描。

## 天赦日与说明编辑位置

- 首页道教“天赦日”排序在道教条目首位，显示金色底、深色加粗文字，仍可点击查看说明。
- 道教、佛教节日说明：app/src/main/java/com/example/huangli/data/real/TymeCalendarCalculator.kt 的 buildTaoFestivals、buildBuddhistFestivals。部分资料先从历法库读取，逐条覆盖文案也应在这里处理。
- 宜忌词条解释：app/src/main/java/com/example/huangli/domain/model/YijiTermGlossary.kt 的 DEFINITIONS。
- 宗教节日显示样式：app/src/main/java/com/example/huangli/ui/home/HomeScreen.kt 的 ReligiousFestivalLine 和 ReligiousFestivalDialog。
- 择日筛选规则及说明：app/src/main/java/com/example/huangli/data/real/election/ 下的 ActivitySuitabilityRules、TraditionalElectionCalculator 和 NatalCompatibilityRules。
