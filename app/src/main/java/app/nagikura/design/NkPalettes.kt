// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

/** The 20 Liquid Glass palettes. Emerald Capital uses a custom warm light surface. */
object NkPalettes {
    val all: List<NkPalette> = listOf(
        NkPalette(
            id = "scholar-blue",
            name = "Scholar Blue",
            description = "Trustworthy and focused; schools, online courses, " +
                "note-taking, and learning management systems.",
            light = PaletteCore(
                background = "#F3F5FF",
                surface = "#FFFFFF",
                primary = "#4F46E5",
                secondary = "#0EA5E9",
                accent = "#F97373",
                highlight = "#DCE4FF",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#A5A0FF",
                secondary = "#55D6F5",
                accent = "#FF9B8F",
                highlight = "#25204A",
            ),
        ),
        NkPalette(
            id = "botanical-classroom",
            name = "Botanical Classroom",
            description = "Organic and calm; reading apps, language learning, " +
                "children's education, and study tools.",
            light = PaletteCore(
                background = "#F2F7F0",
                surface = "#FFFFFF",
                primary = "#427A61",
                secondary = "#83A66A",
                accent = "#D79A63",
                highlight = "#DCEBDA",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#80D6A9",
                secondary = "#B8DC88",
                accent = "#F0B47C",
                highlight = "#17291D",
            ),
        ),
        NkPalette(
            id = "emerald-capital",
            name = "Emerald Capital",
            description = "Trustworthy and fresh; banking, budgeting, expense " +
                "tracking, wealth management, and financial dashboards.",
            light = PaletteCore(
                background = "#F4EDE1",
                surface = "#FAF5EA",
                primary = "#087F5B",
                secondary = "#0F766E",
                accent = "#D6A84F",
                highlight = "#E0E9D8",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#48D6A0",
                secondary = "#5CE1D1",
                accent = "#F4C76A",
                highlight = "#102B20",
            ),
        ),
        NkPalette(
            id = "obsidian-wealth",
            name = "Obsidian Wealth",
            description = "Understated and luxurious; investment apps, portfolio " +
                "tracking, and private banking.",
            light = PaletteCore(
                background = "#F6F3EC",
                surface = "#FFFFFF",
                primary = "#765B36",
                secondary = "#8F3146",
                accent = "#B99A63",
                highlight = "#EDE3D1",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#E5C98C",
                secondary = "#E28A9B",
                accent = "#F2D8A2",
                highlight = "#302419",
            ),
        ),
        NkPalette(
            id = "sage-therapy",
            name = "Sage Therapy",
            description = "Gentle and reassuring; meditation, journaling, sleep " +
                "tracking, and self-care.",
            light = PaletteCore(
                background = "#F2F8F5",
                surface = "#FFFFFF",
                primary = "#3F806B",
                secondary = "#9BBF8B",
                accent = "#E8A69A",
                highlight = "#DCEFE5",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#7BD6B0",
                secondary = "#B6E39A",
                accent = "#FFB3A7",
                highlight = "#142820",
            ),
        ),
        NkPalette(
            id = "arctic-wellness",
            name = "Arctic Wellness",
            description = "Clean and clinical; healthcare portals, patient dashboards, " +
                "and medical scheduling.",
            light = PaletteCore(
                background = "#F0F7FA",
                surface = "#FFFFFF",
                primary = "#287B9B",
                secondary = "#5D9EAF",
                accent = "#D68F9B",
                highlight = "#DCEEF4",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#090909",
                primary = "#65C9E8",
                secondary = "#90DFE8",
                accent = "#FF9FB0",
                highlight = "#102630",
            ),
        ),
        NkPalette(
            id = "focus-lavender",
            name = "Focus Lavender",
            description = "Calm but distinctive; task managers, calendars, project " +
                "management, and note-taking.",
            light = PaletteCore(
                background = "#F4F3FC",
                surface = "#FFFFFF",
                primary = "#6556C8",
                secondary = "#7189D8",
                accent = "#E4A95E",
                highlight = "#E5E0FA",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#B2A3FF",
                secondary = "#91B2FF",
                accent = "#FFD080",
                highlight = "#211C3C",
            ),
        ),
        NkPalette(
            id = "midnight-productivity",
            name = "Midnight Productivity",
            description = "Technical and focused; professional tools and advanced dashboards.",
            light = PaletteCore(
                background = "#F1F4F8",
                surface = "#FFFFFF",
                primary = "#3659C9",
                secondary = "#536F87",
                accent = "#D18C42",
                highlight = "#DCE6F8",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#89A7FF",
                secondary = "#9AB8D1",
                accent = "#FFC078",
                highlight = "#17213A",
            ),
        ),
        NkPalette(
            id = "neural-spectrum",
            name = "Neural Spectrum",
            description = "Expressive and futuristic; AI assistants, chat apps, " +
                "automation, and intelligent workspaces.",
            light = PaletteCore(
                background = "#F4F1FF",
                surface = "#FFFFFF",
                primary = "#6545D8",
                secondary = "#008EAE",
                accent = "#D65CA8",
                highlight = "#E7DFFF",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#B29AFF",
                secondary = "#61DFFF",
                accent = "#FF83C9",
                highlight = "#21143D",
            ),
        ),
        NkPalette(
            id = "cyber-aurora",
            name = "Cyber Aurora",
            description = "Technical and energetic; programming environments, " +
                "terminals, cybersecurity, and utilities.",
            light = PaletteCore(
                background = "#EFF5F6",
                surface = "#FFFFFF",
                primary = "#087E8B",
                secondary = "#5155B9",
                accent = "#B14F8C",
                highlight = "#D6EBEB",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#080808",
                primary = "#54E4DF",
                secondary = "#999BFF",
                accent = "#F57EC3",
                highlight = "#102C30",
            ),
        ),
        NkPalette(
            id = "electric-bloom",
            name = "Electric Bloom",
            description = "Expressive and colorful; graphic design, photography, " +
                "illustration, and content creation.",
            light = PaletteCore(
                background = "#FFF2F8",
                surface = "#FFFFFF",
                primary = "#D9468F",
                secondary = "#5B5CE2",
                accent = "#F28B36",
                highlight = "#F9DCEB",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#FF78B7",
                secondary = "#A8A0FF",
                accent = "#FFB05C",
                highlight = "#321326",
            ),
        ),
        NkPalette(
            id = "modern-atelier",
            name = "Modern Atelier",
            description = "Warm and editorial; fashion, shopping, marketplaces, " +
                "product catalogs, and retail.",
            light = PaletteCore(
                background = "#FFF7F0",
                surface = "#FFFFFF",
                primary = "#C64E32",
                secondary = "#3157B7",
                accent = "#72A95A",
                highlight = "#F6E3D5",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#FF8A6E",
                secondary = "#91AEFF",
                accent = "#A9E77A",
                highlight = "#321B17",
            ),
        ),
        NkPalette(
            id = "coastal-escape",
            name = "Coastal Escape",
            description = "Relaxed and adventurous; travel booking, maps, tourism, " +
                "hotels, and trip planning.",
            light = PaletteCore(
                background = "#F0F8FA",
                surface = "#FFFFFF",
                primary = "#087E8B",
                secondary = "#E77C45",
                accent = "#C5A36A",
                highlight = "#D8EEF0",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#090909",
                primary = "#5BE0E4",
                secondary = "#FFA273",
                accent = "#EBCB88",
                highlight = "#102629",
            ),
        ),
        NkPalette(
            id = "social-orchid",
            name = "Social Orchid",
            description = "Friendly and lively; messaging, communities, social " +
                "networks, and collaboration.",
            light = PaletteCore(
                background = "#FFF3F2",
                surface = "#FFFFFF",
                primary = "#D94F70",
                secondary = "#8D63D7",
                accent = "#F3A14B",
                highlight = "#F9E0E2",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#FF7D9C",
                secondary = "#B69BFF",
                accent = "#FFC078",
                highlight = "#30141F",
            ),
        ),
        NkPalette(
            id = "neon-cinema",
            name = "Neon Cinema",
            description = "Immersive and vivid; streaming, music, video editing, and " +
                "media libraries.",
            light = PaletteCore(
                background = "#F4F1FA",
                surface = "#FFFFFF",
                primary = "#6541C8",
                secondary = "#D93C9A",
                accent = "#00A9C7",
                highlight = "#E6DDF6",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#080808",
                primary = "#B99AFF",
                secondary = "#FF77CB",
                accent = "#61E5F2",
                highlight = "#211333",
            ),
        ),
        NkPalette(
            id = "kinetic-lime",
            name = "Kinetic Lime",
            description = "Energetic and high-contrast; workout tracking, running, " +
                "sports analytics, and gym apps.",
            light = PaletteCore(
                background = "#F4F8ED",
                surface = "#FFFFFF",
                primary = "#467D22",
                secondary = "#1769AA",
                accent = "#E56A2F",
                highlight = "#E2EED3",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#090909",
                primary = "#B5F36D",
                secondary = "#63B8FF",
                accent = "#FF9864",
                highlight = "#1C2B11",
            ),
        ),
        NkPalette(
            id = "forest-canopy",
            name = "Forest Canopy",
            description = "Natural and grounded; climate tracking, gardening, " +
                "sustainability, and nature services.",
            light = PaletteCore(
                background = "#F1F7F0",
                surface = "#FFFFFF",
                primary = "#286344",
                secondary = "#A3B85A",
                accent = "#B86D4B",
                highlight = "#DFEBDD",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#090909",
                primary = "#71D69A",
                secondary = "#D0E77D",
                accent = "#E99A78",
                highlight = "#15291B",
            ),
        ),
        NkPalette(
            id = "saffron-kitchen",
            name = "Saffron Kitchen",
            description = "Warm and appetizing; recipes, restaurants, meal planners, " +
                "delivery, and cooking assistants.",
            light = PaletteCore(
                background = "#FFF7EA",
                surface = "#FFFFFF",
                primary = "#B94A35",
                secondary = "#D99B22",
                accent = "#4F8755",
                highlight = "#F8E9CB",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#FF8B72",
                secondary = "#FFD166",
                accent = "#8EE0A2",
                highlight = "#302213",
            ),
        ),
        NkPalette(
            id = "champagne-noir",
            name = "Champagne Noir",
            description = "Elegant and restrained; luxury brands, hotels, concierge " +
                "apps, and premium products.",
            light = PaletteCore(
                background = "#F7F3EC",
                surface = "#FFFFFF",
                primary = "#765B36",
                secondary = "#8F3146",
                accent = "#B99A63",
                highlight = "#EDE4D6",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#090909",
                primary = "#E5C98C",
                secondary = "#E28A9B",
                accent = "#F2D8A2",
                highlight = "#302419",
            ),
        ),
        NkPalette(
            id = "candy-universe",
            name = "Candy Universe",
            description = "Playful and welcoming; children's learning, games, and " +
                "interactive experiences.",
            light = PaletteCore(
                background = "#F5F4FF",
                surface = "#FFFFFF",
                primary = "#5D5AE6",
                secondary = "#F06E9C",
                accent = "#E5B83F",
                highlight = "#E9E5FF",
            ),
            dark = PaletteCore(
                background = "#000000",
                surface = "#0A0A0A",
                primary = "#A7A2FF",
                secondary = "#FF91BC",
                accent = "#FFD76A",
                highlight = "#251C42",
            ),
        ),
    )

    val default: NkPalette = all.first { it.id == "emerald-capital" }

    fun byId(id: String?): NkPalette = all.firstOrNull { it.id == id } ?: default
}
