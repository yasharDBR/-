package com.example.data

data class IranianCity(
    val id: String,
    val nameFa: String,
    val provinceFa: String,
    val latitude: Double,
    val longitude: Double
)

object IranCities {
    val defaultCity = IranianCity(
        id = "tehran",
        nameFa = "تهران",
        provinceFa = "تهران",
        latitude = 35.6892,
        longitude = 51.3890
    )

    val all: List<IranianCity> = listOf(
        defaultCity,
        IranianCity("mashhad", "مشهد", "خراسان رضوی", 36.2605, 59.6168),
        IranianCity("isfahan", "اصفهان", "اصفهان", 32.6546, 51.6680),
        IranianCity("shiraz", "شیراز", "فارس", 29.5918, 52.5837),
        IranianCity("tabriz", "تبریز", "آذربایجان شرقی", 38.0962, 46.2738),
        IranianCity("karaj", "کرج", "البرز", 35.8400, 50.9391),
        IranianCity("ahvaz", "اهواز", "خوزستان", 31.3183, 48.6706),
        IranianCity("qom", "قم", "قم", 34.6416, 50.8746),
        IranianCity("kermanshah", "کرمانشاه", "کرمانشاه", 34.3142, 47.0650),
        IranianCity("urmia", "ارومیه", "آذربایجان غربی", 37.5527, 45.0761),
        IranianCity("rasht", "رشت", "گیلان", 37.2808, 49.5832),
        IranianCity("zahedan", "زاهدان", "سیستان و بلوچستان", 29.4963, 60.8629),
        IranianCity("hamedan", "همدان", "همدان", 34.7982, 48.5146),
        IranianCity("kerman", "کرمان", "کرمان", 30.2839, 57.0834),
        IranianCity("yazd", "یزد", "یزد", 31.8974, 54.3569),
        IranianCity("ardabil", "اردبیل", "اردبیل", 38.2498, 48.2933),
        IranianCity("bandar_abbas", "بندرعباس", "هرمزگان", 27.1865, 56.2808),
        IranianCity("arak", "اراک", "مرکزی", 34.0954, 49.7013),
        IranianCity("eslamshahr", "اسلامشهر", "تهران", 35.5522, 51.2350),
        IranianCity("zanjan", "زنجان", "زنجان", 36.6736, 48.4787),
        IranianCity("sanandaj", "سنندج", "کردستان", 35.3219, 46.9862),
        IranianCity("qazvin", "قزوین", "قزوین", 36.2797, 50.0049),
        IranianCity("khorramabad", "خرم‌آباد", "لرستان", 33.4878, 48.3558),
        IranianCity("gorgan", "گرگان", "گلستان", 36.8427, 54.4439),
        IranianCity("sari", "ساری", "مازندران", 36.5633, 53.0601),
        IranianCity("bojnurd", "بجنورد", "خراسان شمالی", 37.4747, 57.3290),
        IranianCity("bushehr", "بوشهر", "بوشهر", 28.9234, 50.8203),
        IranianCity("birjand", "بیرجند", "خراسان جنوبی", 32.8663, 59.2211),
        IranianCity("ilam", "ایلام", "ایلام", 33.6374, 46.4227),
        IranianCity("shahrekord", "شهرکرد", "چهارمحال و بختیاری", 32.3256, 50.8644),
        IranianCity("semnan", "سمنان", "سمنان", 35.5769, 53.3953),
        IranianCity("yasuj", "یاسوج", "کهگیلویه و بویراحمد", 30.6682, 51.5880),
        IranianCity("kashan", "کاشان", "اصفهان", 33.9850, 51.4100),
        IranianCity("kish", "کیش", "هرمزگان", 26.5578, 53.9803),
        IranianCity("chabahar", "چابهار", "سیستان و بلوچستان", 25.2919, 60.6430),
        IranianCity("dezful", "دزفول", "خوزستان", 32.3811, 48.4058)
    )

    fun findById(id: String?): IranianCity {
        return all.firstOrNull { it.id == id } ?: defaultCity
    }
}
