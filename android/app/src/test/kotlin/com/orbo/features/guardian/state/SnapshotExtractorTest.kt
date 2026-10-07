package com.orbo.features.guardian.state

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class Node(
    override val text: CharSequence? = null,
    override val contentDescription: CharSequence? = null,
    override val className: CharSequence? = null,
    override val viewIdResourceName: String? = null,
    override val isVisibleToUser: Boolean = true,
    private val children: List<Node> = emptyList(),
) : NodeView {
    override val childCount: Int get() = children.size
    override fun child(index: Int): NodeView? = children.getOrNull(index)
}

class SnapshotExtractorTest {
    @Test
    fun collectsVisibleTextAndDescriptionsDepthFirst() {
        val root = Node(children = listOf(
            Node(text = "Obby Tower"), Node(contentDescription = "Play", children = listOf(Node(text = "Chat · Builder_99"))),
            Node(text = "hidden", isVisibleToUser = false),
        ))
        assertEquals("Obby Tower Play Chat · Builder_99", collectText(root))
    }

    @Test
    fun textIsBoundedToTheBrainBudget() {
        val root = Node(children = List(100) { Node(text = "x".repeat(100)) })
        assertEquals(MAX_SNAPSHOT_CHARS, collectText(root).length)
    }

    @Test
    fun urlComesFromTheAddressBarOrAHostLikeEditField() {
        val chrome = Node(children = listOf(Node(text = "onlyfans.com/x", viewIdResourceName = "com.android.chrome:id/url_bar")))
        assertEquals("onlyfans.com/x", findUrl(chrome)?.removePrefix("https://"))
        val generic = Node(children = listOf(Node(text = "pbskids.org", className = "android.widget.EditText")))
        assertEquals("pbskids.org", findUrl(generic)?.removePrefix("https://"))
        assertNull(findUrl(Node(children = listOf(Node(text = "hello world", className = "android.widget.EditText")))))
        assertTrue(findUrl(null) == null)
    }
}
