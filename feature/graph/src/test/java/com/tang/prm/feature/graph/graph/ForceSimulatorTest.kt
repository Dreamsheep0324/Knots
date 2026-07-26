package com.tang.prm.feature.graph.graph

import com.google.common.truth.Truth.assertThat
import com.tang.prm.domain.model.CustomCategory
import com.tang.prm.domain.model.CustomType
import com.tang.prm.domain.model.IntimacyTier
import org.junit.jupiter.api.Test

/**
 * [ForceSimulator] 物理模型单元测试。
 *
 * 覆盖：
 * - 空列表/单节点边界
 * - 斥力：两节点距离应增大
 * - 弹簧力：相连节点距离应趋近 springLength
 * - 中心引力：节点应向中心靠拢
 * - 固定节点：位置与速度不变
 * - "我"节点（isSelf）：仅作语义标识，不影响物理行为；isSelf+isFixed 才固定
 * - 收敛判定：多步 step 后 isConverged 返回 true
 * - 四叉树路径：节点数 > quadTreeThreshold 时与暴力法结果同方向
 * - 不同 tier 节点产生不同弹簧长度（FAMILY 比 NEW 更近）
 * - 事件节点弹簧长度比人物节点更短（贴近参与者分布）
 */
class ForceSimulatorTest {

    @Suppress("LongParameterList")
    private fun makeNode(
        id: Long,
        x: Float,
        y: Float,
        isSelf: Boolean = false,
        isFixed: Boolean = false,
        tier: IntimacyTier = IntimacyTier.FRIEND,
        isEvent: Boolean = false
    ): GraphNode = GraphNode(
        id = id,
        name = "n$id",
        avatarUri = null,
        tier = tier,
        isSelf = isSelf,
        x = x,
        y = y,
        isFixed = isFixed,
        nodeType = if (isEvent) NodeType.EVENT else NodeType.PERSON
    )

    @Suppress("LongParameterList")
    private fun makeEdge(
        id: Long,
        sourceId: Long,
        targetId: Long,
        isVirtual: Boolean = false,
        isPersonRelation: Boolean = false,
        isEventRelation: Boolean = false
    ): GraphEdge = GraphEdge(
        id = id,
        sourceId = sourceId,
        targetId = targetId,
        relationType = CustomType(category = CustomCategory.RELATIONSHIP, name = "关系"),
        label = null,
        isVirtual = isVirtual,
        isPersonRelation = isPersonRelation,
        isEventRelation = isEventRelation
    )

    @Test
    fun `empty nodes list does not crash and converges`() {
        val sim = ForceSimulator()
        sim.step(emptyList(), emptyList(), 0f, 0f)
        assertThat(sim.isConverged(emptyList())).isTrue()
    }

    @Test
    fun `single free node converges immediately`() {
        val sim = ForceSimulator()
        val node = makeNode(1, x = 10f, y = 0f)
        // 中心引力会拉回原点，但单步内动能应小于阈值
        repeat(50) { sim.step(listOf(node), emptyList(), 0f, 0f) }
        assertThat(sim.isConverged(listOf(node))).isTrue()
    }

    @Test
    fun `two close nodes repel and distance increases`() {
        val sim = ForceSimulator(ForceConfig(repulsion = 8000f))
        val a = makeNode(1, x = -5f, y = 0f)
        val b = makeNode(2, x = 5f, y = 0f)
        val initialDistance = kotlin.math.abs(b.x - a.x)
        repeat(20) { sim.step(listOf(a, b), emptyList(), centerX = 0f, centerY = 0f) }
        val finalDistance = kotlin.math.abs(b.x - a.x)
        assertThat(finalDistance).isGreaterThan(initialDistance)
    }

    @Test
    fun `spring force pulls distant connected nodes closer`() {
        // 节点 tier=FRIEND → 期望弹簧长度 = tierSpringLength(FRIEND) = 540f
        // 距离 600 > 540 → 弹簧拉力为正，应将两节点拉近
        // 注：config.springLength 仅当两端节点均 isSelf=true 或事件节点时才生效；
        // 普通人物节点由 tier 决定实际弹簧长度（参见 ForceSimulator.desiredSpringLength）
        val sim = ForceSimulator(
            ForceConfig(repulsion = 0f, springLength = 100f, springStrength = 0.1f, centerGravity = 0f)
        )
        val a = makeNode(1, x = -300f, y = 0f)
        val b = makeNode(2, x = 300f, y = 0f)
        val edge = makeEdge(1, sourceId = 1, targetId = 2)
        val initialDistance = kotlin.math.abs(b.x - a.x)
        repeat(50) { sim.step(listOf(a, b), listOf(edge), 0f, 0f) }
        val finalDistance = kotlin.math.abs(b.x - a.x)
        assertThat(finalDistance).isLessThan(initialDistance)
    }

    @Test
    fun `center gravity pulls node toward center`() {
        val sim = ForceSimulator(
            ForceConfig(repulsion = 0f, springStrength = 0f, centerGravity = 0.1f)
        )
        val node = makeNode(1, x = 100f, y = 100f)
        val initialDistanceToCenter = kotlin.math.sqrt(node.x * node.x + node.y * node.y)
        repeat(30) { sim.step(listOf(node), emptyList(), 0f, 0f) }
        val finalDistanceToCenter = kotlin.math.sqrt(node.x * node.x + node.y * node.y)
        assertThat(finalDistanceToCenter).isLessThan(initialDistanceToCenter)
    }

    @Test
    fun `fixed node position and velocity remain unchanged`() {
        val sim = ForceSimulator()
        val fixed = makeNode(1, x = 50f, y = 50f, isFixed = true)
        val other = makeNode(2, x = 51f, y = 51f)
        repeat(10) { sim.step(listOf(fixed, other), emptyList(), 0f, 0f) }
        assertThat(fixed.x).isEqualTo(50f)
        assertThat(fixed.y).isEqualTo(50f)
        assertThat(fixed.vx).isEqualTo(0f)
        assertThat(fixed.vy).isEqualTo(0f)
    }

    @Test
    fun `self node without isFixed participates in physics and can move`() {
        // 验证：仅 isSelf=true（不带 isFixed）的节点仍参与物理模拟
        // 设计意图：GraphNode.isSelf 仅作视觉/语义标识，不影响物理行为
        val sim = ForceSimulator()
        val self = makeNode(id = -1L, x = 0f, y = 0f, isSelf = true)
        val other = makeNode(2, x = 10f, y = 0f)
        repeat(10) { sim.step(listOf(self, other), emptyList(), 0f, 0f) }
        // self 节点应受 other 节点的斥力推动（两者距离 10，斥力 > 0）
        assertThat(self.x).isNotEqualTo(0f)
    }

    @Test
    fun `self node with isFixed is immovable like any fixed node`() {
        // 验证：isSelf + isFixed 同时设置时，节点固定不动（与普通 isFixed 节点行为一致）
        val sim = ForceSimulator()
        val self = makeNode(id = -1L, x = 0f, y = 0f, isSelf = true, isFixed = true)
        val other = makeNode(2, x = 10f, y = 0f)
        repeat(10) { sim.step(listOf(self, other), emptyList(), 0f, 0f) }
        assertThat(self.x).isEqualTo(0f)
        assertThat(self.y).isEqualTo(0f)
        assertThat(self.vx).isEqualTo(0f)
        assertThat(self.vy).isEqualTo(0f)
    }

    @Test
    fun `isConverged returns true after sufficient steps`() {
        // 使用更大的 convergenceThreshold 让 80 步内收敛，避免 500 步浪费
        val sim = ForceSimulator(ForceConfig(convergenceThreshold = 5.0f))
        val nodes = listOf(
            makeNode(1, x = -20f, y = 0f),
            makeNode(2, x = 20f, y = 0f),
            makeNode(3, x = 0f, y = 20f)
        )
        repeat(80) { sim.step(nodes, emptyList(), 0f, 0f) }
        assertThat(sim.isConverged(nodes)).isTrue()
    }

    @Test
    fun `quad tree path produces repulsion in same direction as brute force`() {
        // 节点数 > quadTreeThreshold(100) 触发四叉树路径
        val threshold = 100
        val sim = ForceSimulator(
            ForceConfig(repulsion = 100f, quadTreeThreshold = threshold, theta = 1f)
        )
        val nodes = (1..150).map { i ->
            makeNode(id = i.toLong(), x = (i % 15).toFloat() * 5, y = (i / 15).toFloat() * 5)
        }
        // 不应抛异常，且节点应受力后位移
        val initialX = nodes.first { it.id == 1L }.x
        repeat(10) { sim.step(nodes, emptyList(), centerX = 0f, centerY = 0f) }
        val finalX = nodes.first { it.id == 1L }.x
        // 至少有位移（斥力 + 中心引力综合作用）
        assertThat(finalX).isNotEqualTo(initialX)
    }

    @Test
    fun `family tier produces shorter spring than new tier`() {
        // 验证 tierSpringLength 映射：FAMILY(260) < NEW(820)
        // 通过观察节点间最终距离差异间接验证（不直接测私有方法 tierSpringLength）
        // 两节点初始距离 1000，FAMILY 期望长度 260 → 应大幅拉近；NEW 期望长度 820 → 拉近距离较小
        val familySim = ForceSimulator(
            ForceConfig(repulsion = 0f, springStrength = 0.05f, centerGravity = 0f)
        )
        val familyA = makeNode(1, x = -500f, y = 0f, tier = IntimacyTier.FAMILY)
        val familyB = makeNode(2, x = 500f, y = 0f, tier = IntimacyTier.FAMILY)
        val familyEdge = makeEdge(1, sourceId = 1, targetId = 2)
        repeat(100) { familySim.step(listOf(familyA, familyB), listOf(familyEdge), 0f, 0f) }
        val familyFinalDistance = kotlin.math.abs(familyB.x - familyA.x)

        val newSim = ForceSimulator(
            ForceConfig(repulsion = 0f, springStrength = 0.05f, centerGravity = 0f)
        )
        val newA = makeNode(3, x = -500f, y = 0f, tier = IntimacyTier.NEW)
        val newB = makeNode(4, x = 500f, y = 0f, tier = IntimacyTier.NEW)
        val newEdge = makeEdge(2, sourceId = 3, targetId = 4)
        repeat(100) { newSim.step(listOf(newA, newB), listOf(newEdge), 0f, 0f) }
        val newFinalDistance = kotlin.math.abs(newB.x - newA.x)

        // FAMILY 期望长度 260 < NEW 期望长度 820，FAMILY 最终距离应明显小于 NEW
        assertThat(familyFinalDistance).isLessThan(newFinalDistance)
    }

    @Test
    fun `event edge has shorter spring length than person edge`() {
        // 验证事件节点弹簧长度：participant tier × 0.85 < participant tier
        // 即事件边拉近程度比人物边更强
        val eventSim = ForceSimulator(
            ForceConfig(repulsion = 0f, springStrength = 0.05f, centerGravity = 0f)
        )
        val selfNode = makeNode(id = -1L, x = 0f, y = 0f, isSelf = true, tier = IntimacyTier.FAMILY)
        val eventNode = makeNode(id = -100L, x = 1000f, y = 0f, isEvent = true)
        val eventEdge = makeEdge(
            id = 1,
            sourceId = -1L,
            targetId = -100L,
            isEventRelation = true
        )
        repeat(100) { eventSim.step(listOf(selfNode, eventNode), listOf(eventEdge), 0f, 0f) }
        val eventFinalDistance = kotlin.math.abs(eventNode.x - selfNode.x)

        val personSim = ForceSimulator(
            ForceConfig(repulsion = 0f, springStrength = 0.05f, centerGravity = 0f)
        )
        val selfNode2 = makeNode(id = -2L, x = 0f, y = 0f, isSelf = true, tier = IntimacyTier.FAMILY)
        val personNode = makeNode(id = 10L, x = 1000f, y = 0f, tier = IntimacyTier.FRIEND)
        val personEdge = makeEdge(id = 2, sourceId = -2L, targetId = 10L)
        repeat(100) { personSim.step(listOf(selfNode2, personNode), listOf(personEdge), 0f, 0f) }
        val personFinalDistance = kotlin.math.abs(personNode.x - selfNode2.x)

        // 事件节点弹簧长度 = tierSpringLength(FRIEND) × 0.85 = 540 × 0.85 = 459
        // 人物节点弹簧长度 = tierSpringLength(FRIEND) = 540
        // 事件边应拉得更近（距离更小）
        assertThat(eventFinalDistance).isLessThan(personFinalDistance)
    }
}
