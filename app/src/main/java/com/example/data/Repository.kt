package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PaladinRepository(private val paladinDao: PaladinDao) {
    val userStats: Flow<UserStats?> = paladinDao.getUserStats()
    val figures: Flow<List<UnlockedFigure>> = paladinDao.getFigures()
    val collectionItems: Flow<List<UnlockedCollectionItem>> = paladinDao.getCollectionItems()

    suspend fun saveUserStats(stats: UserStats) {
        paladinDao.insertUserStats(stats)
    }

    suspend fun saveFigures(figures: List<UnlockedFigure>) {
        paladinDao.insertFigures(figures)
    }

    suspend fun saveCollectionItems(items: List<UnlockedCollectionItem>) {
        paladinDao.insertCollectionItems(items)
    }

    suspend fun unlockFigure(id: String) {
        paladinDao.unlockFigure(id, true)
    }

    suspend fun unlockCollectionItem(id: String) {
        paladinDao.unlockCollectionItem(id, true)
    }

    suspend fun seedDatabaseIfNeeded() {
        val currentStats = userStats.firstOrNull()
        if (currentStats == null) {
            paladinDao.insertUserStats(UserStats())
        }

        val currentFigures = figures.firstOrNull() ?: emptyList()
        if (currentFigures.isEmpty()) {
            val initialFigures = listOf(
                UnlockedFigure(
                    id = "cleopatra",
                    name = "Cleopatra",
                    title = "Queen of Egypt",
                    rarity = "LEGENDARY",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDQ1g_gg52B4gLErePQheslH-hcrcOTXQGmP2uD2HOImhRGxKfNQe_MqELKbTPbt5Mw46HatsgK52e5wCyL1tpbKSsz4am0Zgwllani9O60gzynEAGTvj3zmiEle8yGX_7-IJAcDVBwb8ht03pdE8xKKFr9eP2335EV4T0Q6v8e_o6UT89X1nbbuK-Wt-8-UppOzdEazYla0rsoby2c4WEuSDfX2oE79DLdHmdLcx1UVH6U60mARccFt_1DqyqDWfoE1BwwM3fwE68",
                    isUnlocked = false
                ),
                UnlockedFigure(
                    id = "caesar",
                    name = "Julius Caesar",
                    title = "Roman Dictator",
                    rarity = "EPIC",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuApDdlyUN2XknhMaNmx86r6AWPDQHJvgsJ9IL2VsMdBD7sx9SJfRCTzjBtjlr2boU51RR0sAew0wx1VFyBF3aGupX6rymaPzoWV89et2CG_jVVYHM47mA1ZnbOHyEtaszjweb8G01VmRXHsPx9WLLJBs_8h5V1Ul7WZnswMi0-u6zEL3mDm51S5P4ElPtbDvqgDV7EopXs1Swn7AqAVyA_mVhOlTghR3px5MN68rBmBOcSveDCaFFWAk1yBgH_dA5F5j9Bipap2u-Y",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "aurelius",
                    name = "Marcus Aurelius",
                    title = "Stoic Emperor",
                    rarity = "RARE",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDkUClPzfWRoLhPWm-S4myHn2tT5WNUwVP5IG6rgg3sFiaryNsiYvr1c6qp1ajZ3G2r1L8fKVxHgLws24jCKoIK2V9DDcd0v7KCK4RV4fSZIbvtT0iSgvd-jTIvS6YDxDdJLndXTIunYF4MxZympB97zK2YsVDJzCBT9K0wmQvqSNCHFcxB7WhDBQh5xq6pkVaDd_ZqjfbJliTJYmsw5iTf0kc-Mof2bJSH9bBPyDjmfAO5-oVXK1cgWx4W9XpfCiT2q4vKmRSnjm0",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "boudica",
                    name = "Boudica",
                    title = "Warrior Queen",
                    rarity = "EPIC",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuB_w231pGeNNDNj03UY-lgr6nDN7zCI7sM115YACV1h3SBfxgdtsxFghhirjCtClfxHsUegGIIwdlK5Dr8VYW0vQ05M2ELNe0J6sRf2vUdgm2WWhXU1WTPiqni5A-d6mQufXyMTv_kDF6pFdC4Lg-6OdsT2w3ONS0D0EYpNviaLBeSV2n2NnOq3S-_UzTJr9w6CBPIonwUJ9QETnLyl2kAAzifrPsY-SeW85m9MX6sEBxOORxLZD_CX5J6Y3Ia-scTLcsVzRUysu4Y",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "alexander",
                    name = "Alexander III",
                    title = "King of Macedon",
                    rarity = "LEGENDARY",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuB7RzZmy_IJpZmiS-avhX8uwKQ8lk5OhvvpwNbAHluN3HLURUrSpNefLrGtWMX3mvN1AxV2-e-1SwuRF_2cCZvIzOTBiTzXVnMCRxFgYRajLc6Jlfy1ljSZ5FlcUssp_PGWDXS5rhOdf29NQTgW3yJ8BDSG_HDjuST2epjszeyUGEkjCMPRXhz-Ogwt0VjaN8ZytWtfdbWqyQvgDZNBsiCL_qOewwJWyDS30PBdO1kNfDi_vOWKqKA6TM2DbkgVgAg6CCGxLK2isSc",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "lincoln",
                    name = "Abraham Lincoln",
                    title = "The 16th President",
                    rarity = "EPIC",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBP3E6U9aa5ofmfz9Wjwaykuu-BKcZ1DHBKqMK8r3AaUwX-7BMi9WxCiRVQCmlXsi-PhrCa6Wy-txoTq7vucpkoMJktnHuN9gDtZsl_8uuC-3BXgbJdXVpHb7qDWSaQp905iAjch_3wsB4d5mg87Wan7sz4LyH02RSsSzHsatKBjr0e9SOIXLVIl5i8rTK2w2Zv370Crrqvk_2C12XRJRR826OXgYDydJflhWIqFRi67LP3kTnEGmb6mgO-O79dlYrN_8ny2HpJ5ww",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "napoleon",
                    name = "Napoleon I",
                    title = "Emperor of France",
                    rarity = "EPIC",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuC2XUhwsthXeQbklUMenfE-MOBxLF2Uh1sMBWoSxYSN8sjBair8cVMzAUIjq8iQUEyW26wtbdjhicQoG-qVyUB1EACm2bt7p6cbii9jOARn_gzYOPGEEEJsT9vdkhVga8WwMVvAbeeIA6hK4BQAb_drlR16rkmXkziXs-5Tn79iLyF23yH6t605nKUZdzl8Nwy1_q6vlRgcwwyPYoaMH3ImLsUmJht3i0VfLb848KlnMLX4m18z4z9eOaVrNkCmSsIg2rASUBCya24",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "joanofarc",
                    name = "Joan of Arc",
                    title = "The Maid of Orléans",
                    rarity = "EPIC",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBr7emrBERHSchhigN7c3_3-kSp6CbDCOdUcd57F0XBUjB7NhnJULxyXVWEDc3x_hCBVQpn4AtOjN3rTbGG9wzIWnz2hTHaZ8VGu2yWcq0urciyCZKnwugeBwu8mOx2lubJSODCEuqA8fRWeZRYQKYzkphctlt4BxhBFc8mqRc9P7pbgs0EsYNXLNNOek7BOLxHd1rnfv2rM5EoioKpIJciwimDfNru4xKcaL7BnZHp1zQlX_BWV4QHvJslQLG_FMQzSQXDkX7e_t0",
                    isUnlocked = true
                ),
                UnlockedFigure(
                    id = "genghiskhan",
                    name = "Genghis Khan",
                    title = "Founder of Mongol Empire",
                    rarity = "LEGENDARY",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuB6sqVdSHzbCBC7iTs8IIvlY9QlKcgdBtxnbIoQkywoF0J5y7s9QEBsVraBUWmtFrAq7Y5jspjN6WrFknccuiPx1VjgAhU51kmheSxmCHIdqz8xKT6FM8U84QZ2fFAIyWGW09_T4BXtqtlGCuIIcjxOobu6RVcVehvCRnjkT9_kx6C3smFmMj9IUyKtlCY6A4GtsR6oAKt0fbNfQUUMUjPrjC7Lv2boYUKh5mhi_jlKpjyDINVSpeXdA0CiLRReIixlp_dvmCCGkbU",
                    isUnlocked = true
                )
            )
            paladinDao.insertFigures(initialFigures)
        }

        val currentItems = collectionItems.firstOrNull() ?: emptyList()
        if (currentItems.isEmpty()) {
            val initialItems = listOf(
                UnlockedCollectionItem("golden_laurel", "Golden Laurel", "emoji_events", true),
                UnlockedCollectionItem("marble_bust", "Marble Bust", "account_circle", true),
                UnlockedCollectionItem("bronze_denarius", "Bronze Denarius", "token", true),
                UnlockedCollectionItem("locked_item", "Locked", "lock", false)
            )
            paladinDao.insertCollectionItems(initialItems)
        }
    }
}
