package com.example.data.model

object AnimeCatalog {

    // Reliable public MP4 streams that render smoothly in ExoPlayer
    private const val STREAM_VIDEO_1 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_VIDEO_2 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_VIDEO_3 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_VIDEO_4 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    private const val STREAM_VIDEO_5 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4"

    val seriesList: List<AnimeSeries> = listOf(
        // DONGHUA 1: Battle Through The Heavens
        AnimeSeries(
            id = "btth",
            title = "Battle Through the Heavens (Doupo Cangqiong)",
            nativeTitle = "斗破苍穹",
            category = SeriesCategory.DONGHUA,
            synopsis = "Di negeri tanpa sihir di mana yang kuat membuat aturan, Xiao Yan kehilangan seluruh kekuatannya secara misterius. Dipandang rendah oleh klan dan ditolak tunangannya, Xiao Yan bersumpah membangkitkan Dou Qi miliknya di bawah bimbingan Guru Yao Lao dan menaklukkan Api Surgawi.",
            coverUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Kultivasi", "Aksi", "Xianxia", "Petualangan"),
            rating = 9.6f,
            status = "Ongoing",
            studio = "Shanghai Foch Film Culture",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("btth_ep1", 1, "Episode 1: Bangkitnya Roh Api Yao Lao", "23:45", STREAM_VIDEO_1),
                Episode("btth_ep2", 2, "Episode 2: Ujian Alkimia Klan Xiao", "24:10", STREAM_VIDEO_2),
                Episode("btth_ep3", 3, "Episode 3: Menembus Hutan Monster Magis", "22:50", STREAM_VIDEO_3),
                Episode("btth_ep4", 4, "Episode 4: Pertarungan Dou Shi Pertama", "25:00", STREAM_VIDEO_4),
                Episode("btth_ep5", 5, "Episode 5: Rahasia Api Surgawi Lotus Hijau", "24:30", STREAM_VIDEO_5)
            )
        ),

        // DONGHUA 2: Soul Land (Douluo Dalu)
        AnimeSeries(
            id = "soul_land",
            title = "Soul Land (Douluo Dalu)",
            nativeTitle = "斗罗大陆",
            category = SeriesCategory.DONGHUA,
            synopsis = "Tang San, murid sekte Tang terlarang yang terlahir kembali di Benua Douluo. Di dunia tempat jiwa roh menentukan takdir seseorang, Tang San membangkitkan Roh Rumput Perak Biru kembar bersama Palu Langit Cerah.",
            coverUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Fantasi", "Bela Diri", "Romantis", "Kultivasi"),
            rating = 9.5f,
            status = "Tamat",
            studio = "Sparkly Key Animation",
            releaseYear = 2022,
            hasSubIndo = true,
            episodes = listOf(
                Episode("sl_ep1", 1, "Episode 1: Reinkarnasi di Benua Douluo", "21:30", STREAM_VIDEO_2),
                Episode("sl_ep2", 2, "Episode 2: Roh Kembar Palu Langit", "22:15", STREAM_VIDEO_3),
                Episode("sl_ep3", 3, "Episode 3: Akademi Shrek Tujuh Iblis", "24:00", STREAM_VIDEO_4),
                Episode("sl_ep4", 4, "Episode 4: Pertempuran Turnamen Master Jiwa", "23:20", STREAM_VIDEO_1)
            )
        ),

        // DONGHUA 3: Perfect World (Wanmei Shijie)
        AnimeSeries(
            id = "perfect_world",
            title = "Perfect World (Wanmei Shijie)",
            nativeTitle = "完美世界",
            category = SeriesCategory.DONGHUA,
            synopsis = "Lahir di dunia kekacauan kuno dengan Tulang Mahadewa Tertinggi yang direbut secara keji saat bayi, Shi Hao diasuh oleh Penduduk Desa Batu dan Pohon Dewa Liu Shen untuk merebut kembali hak takdir kemegahannya.",
            coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Dewa", "Mitologi", "Xianxia", "Aksi"),
            rating = 9.4f,
            status = "Ongoing",
            studio = "Shanghai Foch Film Culture",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("pw_ep1", 1, "Episode 1: Bayi Ajaib Desa Batu", "22:40", STREAM_VIDEO_3),
                Episode("pw_ep2", 2, "Episode 2: Berkah Pohon Purba Liu Shen", "23:15", STREAM_VIDEO_4),
                Episode("pw_ep3", 3, "Episode 3: Menaklukkan Binatang Suci Purba", "24:10", STREAM_VIDEO_5)
            )
        ),

        // DONGHUA 4: Swallowed Star (Tunshi Xingkong)
        AnimeSeries(
            id = "swallowed_star",
            title = "Swallowed Star (Tunshi Xingkong)",
            nativeTitle = "吞噬星空",
            category = SeriesCategory.DONGHUA,
            synopsis = "Setelah virus RR mengubah hewan bumi menjadi monster mengerikan, Luo Feng bertekad menjadi Petarung Sejati demi melindungi keluarganya, melangkah dari pertahanan bumi hingga penguasa antariksa galaksi.",
            coverUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Sci-Fi", "Mecha", "Kultivasi", "Aksi"),
            rating = 9.3f,
            status = "Ongoing",
            studio = "Sparkly Key Animation",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("ss_ep1", 1, "Episode 1: Ujian Petarung Genomik", "21:50", STREAM_VIDEO_4),
                Episode("ss_ep2", 2, "Episode 2: Kebangkitan Pembaca Roh", "23:05", STREAM_VIDEO_5),
                Episode("ss_ep3", 3, "Episode 3: Perburuan Monster Level Lord", "24:20", STREAM_VIDEO_1)
            )
        ),

        // DONGHUA 5: A Will Eternal (Yi Nian Yong Heng)
        AnimeSeries(
            id = "a_will_eternal",
            title = "A Will Eternal (Yi Nian Yong Heng)",
            nativeTitle = "一念永恒",
            category = SeriesCategory.DONGHUA,
            synopsis = "Bai Xiaochun, seorang pemuda penakut yang terobsesi hidup abadi selamanya, menyalakan dupa pusaka dan ditarik masuk ke sekte kultivasi. Dengan sifat kocak namun jenius alkimia, ia mengguncang seluruh dunia keabadian.",
            coverUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Komedi", "Xianxia", "Alkimia", "Petualangan"),
            rating = 9.2f,
            status = "Ongoing",
            studio = "B.CMAY PICTURES",
            releaseYear = 2022,
            hasSubIndo = true,
            episodes = listOf(
                Episode("awe_ep1", 1, "Episode 1: Pemuda Penakut Pemburu Keabadian", "20:45", STREAM_VIDEO_5),
                Episode("awe_ep2", 2, "Episode 2: Dapur Alkimia Sekte Roh", "21:30", STREAM_VIDEO_1),
                Episode("awe_ep3", 3, "Episode 3: Pil Kura-kura Besi Hitam", "22:15", STREAM_VIDEO_2)
            )
        ),

        // DONGHUA 6: Shrouding the Heavens (Zhe Tian)
        AnimeSeries(
            id = "shrouding_heavens",
            title = "Shrouding the Heavens (Zhe Tian)",
            nativeTitle = "遮天",
            category = SeriesCategory.DONGHUA,
            synopsis = "Sembilan naga raksasa menarik peti mati perunggu kuno jatuh di Gunung Tai, membawa Ye Fan dan teman-temannya melintasi ruang angkasa menuju bintang kuno yang penuh jejak makhluk dewa dan jalur kultivasi purba.",
            coverUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1514565131-fce0801e5785?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Kosmis", "Mitologi", "Xianxia", "Misteri"),
            rating = 9.1f,
            status = "Ongoing",
            studio = "Sparkly Key Animation",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("sth_ep1", 1, "Episode 1: Peti Mati Sembilan Naga", "23:00", STREAM_VIDEO_1),
                Episode("sth_ep2", 2, "Episode 2: Kedatangan di Bintang Tandus Kuno", "22:40", STREAM_VIDEO_2)
            )
        ),

        // ANIME 1: Solo Leveling
        AnimeSeries(
            id = "solo_leveling",
            title = "Solo Leveling (Ore dake Level Up na Ken)",
            nativeTitle = "俺だけレベルアップな件",
            category = SeriesCategory.ANIME,
            synopsis = "Dikenal sebagai 'Hunter Terlemah di Dunia', Sung Jin-Woo terluka parah di Kuil Ganda misterius. Di ambang kematian, ia menerima Quest Rahasia dari 'System' yang memungkinkannya naik level tanpa batas menjadi Shadow Monarch.",
            coverUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Aksi", "Fantasi", "System", "Supernatural"),
            rating = 9.7f,
            status = "Ongoing",
            studio = "A-1 Pictures",
            releaseYear = 2024,
            hasSubIndo = true,
            episodes = listOf(
                Episode("sl_lvl_ep1", 1, "Episode 1: Aku Terbiasa Terluka", "23:50", STREAM_VIDEO_1),
                Episode("sl_lvl_ep2", 2, "Episode 2: Jika Diberi Satu Kesempatan Lagi", "24:15", STREAM_VIDEO_2),
                Episode("sl_lvl_ep3", 3, "Episode 3: Dungeon Rahasia Stasiun Bawah Tanah", "23:40", STREAM_VIDEO_3),
                Episode("sl_lvl_ep4", 4, "Episode 4: Kebangkitan Sang Pemburu Bayangan", "24:50", STREAM_VIDEO_4)
            )
        ),

        // ANIME 2: Frieren: Beyond Journey's End
        AnimeSeries(
            id = "frieren",
            title = "Frieren: Beyond Journey's End (Sousou no Frieren)",
            nativeTitle = "葬送のフリーレン",
            category = SeriesCategory.ANIME,
            synopsis = "Penyihir elf Frieren dan rekan-rekan pahlawannya berhasil mengalahkan Raja Iblis setelah petualangan 10 tahun. Bagi elf yang hidup ribuan tahun, 10 tahun hanyalah sekejap mata. Setelah kepergian sahabatnya, Frieren memulai perjalanan baru untuk memahami arti ikatan manusia.",
            coverUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Fantasi", "Slice of Life", "Petualangan", "Drama"),
            rating = 9.8f,
            status = "Tamat",
            studio = "Madhouse",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("fr_ep1", 1, "Episode 1: Akhir dari Sebuah Petualangan", "24:10", STREAM_VIDEO_2),
                Episode("fr_ep2", 2, "Episode 2: Tak Perlu Mengatakan Sihir Itu Nyata", "23:30", STREAM_VIDEO_3),
                Episode("fr_ep3", 3, "Episode 3: Sihir Pembunuh Iblis Zoltraak", "24:00", STREAM_VIDEO_4)
            )
        ),

        // ANIME 3: Jujutsu Kaisen
        AnimeSeries(
            id = "jujutsu_kaisen",
            title = "Jujutsu Kaisen: Shibuya Incident",
            nativeTitle = "呪術廻戦",
            category = SeriesCategory.ANIME,
            synopsis = "Yuji Itadori menelan jari terkutuk Ryomen Sukuna dan terjun ke dunia Penyihir Jujutsu di bawah bimbingan Satoru Gojo. Rencana penyegelan Gojo di Shibuya memicu pertempuran dahsyat antara kutukan tingkat khusus dan para penyihir.",
            coverUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Aksi", "Kutukan", "Shonen", "Supernatural"),
            rating = 9.5f,
            status = "Ongoing",
            studio = "MAPPA",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("jjk_ep1", 1, "Episode 1: Pintu Masuk Bawah Tanah Shibuya", "23:55", STREAM_VIDEO_3),
                Episode("jjk_ep2", 2, "Episode 2: Domain Expansion Unlimited Void", "24:20", STREAM_VIDEO_4),
                Episode("jjk_ep3", 3, "Episode 3: Amukan Sukuna Api Neraka", "25:10", STREAM_VIDEO_5)
            )
        ),

        // ANIME 4: Demon Slayer (Kimetsu no Yaiba)
        AnimeSeries(
            id = "demon_slayer",
            title = "Demon Slayer: Kimetsu no Yaiba Hashira Training",
            nativeTitle = "鬼滅の刃",
            category = SeriesCategory.ANIME,
            synopsis = "Setelah keluarganya dibantai iblis dan adiknya Nezuko berubah menjadi iblis, Tanjiro Kamado bergabung dengan Korps Pemburu Iblis. Menjelang pertempuran akhir melawan Muzan Kibutsuji, para Hashira melatih Tanjiro ke batas maksimal.",
            coverUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Aksi", "Pedang", "Iblis", "Sejarah"),
            rating = 9.4f,
            status = "Ongoing",
            studio = "ufotable",
            releaseYear = 2024,
            hasSubIndo = true,
            episodes = listOf(
                Episode("ds_ep1", 1, "Episode 1: Menghadapi Hashira Angin & Ular", "24:30", STREAM_VIDEO_4),
                Episode("ds_ep2", 2, "Episode 2: Tekad Sang Pembasmi Iblis", "23:45", STREAM_VIDEO_5)
            )
        ),

        // ANIME 5: Attack on Titan (Shingeki no Kyojin)
        AnimeSeries(
            id = "aot",
            title = "Attack on Titan: The Final Season",
            nativeTitle = "進撃の巨人",
            category = SeriesCategory.ANIME,
            synopsis = "Setelah berabad-abad manusia terkurung di balik tembok raksasa dari ancaman Titan pemakan manusia, Eren Yeager mengetahui kebenaran dunia luar di seberang samudra dan memicu Rumbling yang menentukan nasib seluruh peradaban.",
            coverUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Aksi", "Misteri", "Drama", "Militer"),
            rating = 9.6f,
            status = "Tamat",
            studio = "MAPPA",
            releaseYear = 2023,
            hasSubIndo = true,
            episodes = listOf(
                Episode("aot_ep1", 1, "Episode 1: Gemuruh Rumbling Dimulai", "25:30", STREAM_VIDEO_5),
                Episode("aot_ep2", 2, "Episode 2: Pertarungan Sayap Kebebasan", "26:10", STREAM_VIDEO_1)
            )
        ),

        // ANIME 6: Mushoku Tensei: Jobless Reincarnation
        AnimeSeries(
            id = "mushoku_tensei",
            title = "Mushoku Tensei: Jobless Reincarnation",
            nativeTitle = "無職転生",
            category = SeriesCategory.ANIME,
            synopsis = "Seorang pria pengangguran berusia 34 tahun tewas tertabrak truk dan bereinkarnasi ke dunia magis sebagai bayi bernama Rudeus Greyrat. Bertekad tidak menyia-nyiakan kesempatan hidup kedua, Rudeus belajar sihir sejak dini dan memulai takdir agung.",
            coverUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=600&auto=format&fit=crop&q=80",
            bannerUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=1200&auto=format&fit=crop&q=80",
            genres = listOf("Isekai", "Sihir", "Fantasi", "Petualangan"),
            rating = 9.3f,
            status = "Ongoing",
            studio = "Studio Bind",
            releaseYear = 2024,
            hasSubIndo = true,
            episodes = listOf(
                Episode("mt_ep1", 1, "Episode 1: Kehidupan Baru di Kerajaan Asura", "23:40", STREAM_VIDEO_1),
                Episode("mt_ep2", 2, "Episode 2: Pertemuan dengan Guru Roxy", "24:00", STREAM_VIDEO_2)
            )
        )
    )

    val allSeries: List<AnimeSeries> get() = seriesList

    fun getSeriesById(id: String): AnimeSeries? =
        seriesList.firstOrNull { it.id == id }

    fun getDonghua(): List<AnimeSeries> = filterByCategory(SeriesCategory.DONGHUA)

    fun getAnime(): List<AnimeSeries> = filterByCategory(SeriesCategory.ANIME)

    fun filterByCategory(category: SeriesCategory): List<AnimeSeries> =
        when (category) {
            SeriesCategory.ALL -> seriesList
            SeriesCategory.DONGHUA -> seriesList.filter { it.category == SeriesCategory.DONGHUA }
            SeriesCategory.ANIME -> seriesList.filter { it.category == SeriesCategory.ANIME }
        }

    fun search(query: String): List<AnimeSeries> {
        if (query.isBlank()) return seriesList
        val q = query.trim().lowercase()
        return seriesList.filter {
            it.title.lowercase().contains(q) ||
            it.nativeTitle.lowercase().contains(q) ||
            it.genres.any { g -> g.lowercase().contains(q) } ||
            it.synopsis.lowercase().contains(q)
        }
    }
}
