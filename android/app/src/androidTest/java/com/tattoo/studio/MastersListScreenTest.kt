package com.tattoo.studio

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tattoo.studio.data.remote.dto.UserDto
import com.tattoo.studio.data.remote.dto.RoleDto
import com.tattoo.studio.presentation.masters.MasterItem
import com.tattoo.studio.presentation.masters.StatusBadge
import com.tattoo.studio.presentation.theme.TattooStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MastersListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testMasterItemElementsAreDisplayed() {
        val mockMaster = UserDto(
            id = 1,
            email = "john@example.com",
            fullName = "John Doe",
            avatarUrl = "/uploads/avatars/avatar1.jpg",
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        var onClickCalled = false

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = { onClickCalled = true }
                )
            }
        }

        composeTestRule.onNodeWithText("JOHN DOE").assertIsDisplayed()

        composeTestRule.onNodeWithText("john@example.com").assertIsDisplayed()

        composeTestRule.onNodeWithText("АКТИВЕН").assertIsDisplayed()

        composeTestRule.onNodeWithText("ID: 1").assertIsDisplayed()
    }

    @Test
    fun testMasterItemClick() {
        val mockMaster = UserDto(
            id = 1,
            email = "john@example.com",
            fullName = "John Doe",
            avatarUrl = null,
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        var onClickCalled = false

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = { onClickCalled = true }
                )
            }
        }

        composeTestRule.onNodeWithText("JOHN DOE").performClick()

        assert(onClickCalled)
    }

    @Test
    fun testMasterWithNoAvatar() {
        val mockMaster = UserDto(
            id = 1,
            email = "jane@example.com",
            fullName = "Jane Smith",
            avatarUrl = null,
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("JANE SMITH").assertIsDisplayed()
        composeTestRule.onNodeWithText("jane@example.com").assertIsDisplayed()
    }

    @Test
    fun testActiveStatusBadge() {
        composeTestRule.setContent {
            TattooStudioTheme {
                StatusBadge(status = "active", )
            }
        }

        composeTestRule.onNodeWithText("АКТИВЕН").assertIsDisplayed()
    }

    @Test
    fun testFrozenStatusBadge() {
        composeTestRule.setContent {
            TattooStudioTheme {
                StatusBadge(status = "frozen", )
            }
        }

        composeTestRule.onNodeWithText("ЗАМОРОЖЕН").assertIsDisplayed()
    }

    @Test
    fun testPendingStatusBadge() {
        composeTestRule.setContent {
            TattooStudioTheme {
                StatusBadge(status = "active" )
            }
        }

        composeTestRule.onNodeWithText("ОЖИДАЕТ").assertIsDisplayed()
    }

    @Test
    fun testPendingDeletionStatusBadge() {
        composeTestRule.setContent {
            TattooStudioTheme {
                StatusBadge(status = "pending_deletion", )
            }
        }

        composeTestRule.onNodeWithText("УДАЛЕНИЕ").assertIsDisplayed()
    }

    @Test
    fun testUnknownStatusBadge() {
        composeTestRule.setContent {
            TattooStudioTheme {
                StatusBadge(status = "unknown", )
            }
        }

        composeTestRule.onNodeWithText("НЕИЗВЕСТНО").assertIsDisplayed()
    }

    @Test
    fun testMasterWithFrozenStatus() {
        val mockMaster = UserDto(
            id = 2,
            email = "bob@example.com",
            fullName = "Bob Johnson",
            avatarUrl = null,
            isVerified = true,
            status = "frozen",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("BOB JOHNSON").assertIsDisplayed()
        composeTestRule.onNodeWithText("ЗАМОРОЖЕН").assertIsDisplayed()
    }

    @Test
    fun testMasterWithPendingStatus() {
        val mockMaster = UserDto(
            id = 3,
            email = "alice@example.com",
            fullName = "Alice Williams",
            avatarUrl = null,
            isVerified = false,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "client", 1)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ALICE WILLIAMS").assertIsDisplayed()
        composeTestRule.onNodeWithText("ОЖИДАЕТ").assertIsDisplayed()
    }

    @Test
    fun testMasterWithEmailDisplay() {
        val mockMaster = UserDto(
            id = 1,
            email = "test.master@studio.com",
            fullName = "Test Master",
            avatarUrl = null,
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("test.master@studio.com").assertIsDisplayed()
    }

    @Test
    fun testMasterIdDisplay() {
        val mockMaster = UserDto(
            id = 42,
            email = "test@example.com",
            fullName = "Test Master",
            avatarUrl = null,
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ID: 42").assertIsDisplayed()
    }

    @Test
    fun testMasterNameUppercase() {
        val mockMaster = UserDto(
            id = 1,
            email = "john@example.com",
            fullName = "john doe",
            avatarUrl = null,
            isVerified = true,
            status = "active",
            createdAt = "2024-01-01T00:00:00Z",
            role = RoleDto(1, "master", 2)
        )

        composeTestRule.setContent {
            TattooStudioTheme {
                MasterItem(
                    master = mockMaster,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("JOHN DOE").assertIsDisplayed()
    }
}
