package com.kodequest.app.ui.pixel

/**
 * Sprite pixel art yang digambar langsung di kode (tanpa file gambar).
 * Setiap karakter = 1 piksel; '.' = transparan. Palet: Sweetie 16 (GrafxKid, bebas dipakai) + warna kayu & kulit.
 * Angka '1'..'4' adalah slot warna yang diisi per karakter (topi, baju, celana, aksen).
 */
object Sprites {
    val HUT = sprite(
        "................",
        "................",
        ".......kk.......",
        "......kyyk......",
        ".....kyhyyk.....",
        "....kyyyhyyk....",
        "...kyhyyyyhyk...",
        "..kyyyyhyyyyyk..",
        ".kkkkkkkkkkkkkk.",
        "...kBBBBBBBBk...",
        "...kBmBkkBmBk...",
        "...kBBkmmkBBk...",
        "...kBBkmmkBBk...",
        "...kkkkkkkkkk...",
        "................",
        "................",
    )

    val HOUSE = sprite(
        "................",
        ".......kk.......",
        "......krrk......",
        ".....krrrrk.....",
        "....krrorrrk....",
        "...krrrrrrorrk..",
        "..krrorrrrrrrk..",
        ".kkkkkkkkkkkkkk.",
        "..kwwwwwwwwwwk..",
        "..kwbbwwwwbbwk..",
        "..kwbcwwwwbcwk..",
        "..kwwwwkkwwwwk..",
        "..kwwwkhhkwwwk..",
        "..kwwwkhmkwwwk..",
        "..kkkkkkkkkkkk..",
        "................",
    )

    val FARM = sprite(
        "................",
        "..y...y...y...y.",
        ".yGy.yGy.yGy.yGy",
        "..G...G...G...G.",
        "hBhBhBhBhBhBhBhB",
        "BmBBBmBBBmBBBmBB",
        "..y...y...y...y.",
        ".yGy.yGy.yGy.yGy",
        "..G...G...G...G.",
        "hBhBhBhBhBhBhBhB",
        "BmBBBmBBBmBBBmBB",
        "................",
    )

    val MARKET = sprite(
        "................",
        "..kkkkkkkkkkkk..",
        ".krwrwrwrwrwrwk.",
        ".krwrwrwrwrwrwk.",
        "kkkkkkkkkkkkkkkk",
        "..kh........hk..",
        "..kh........hk..",
        "..kh.o.y.r..hk..",
        ".kkkkkkkkkkkkkk.",
        ".khhhhhhhhhhhhk.",
        ".kBBBBBBBBBBBBk.",
        ".kBBmBBBBBBmBBk.",
        ".kkkkkkkkkkkkkk.",
        "................",
    )

    val LIBRARY = sprite(
        "................",
        ".......kk.......",
        ".....kkbbkk.....",
        "...kkbbbbbbkk...",
        ".kkbbbbbbbbbbkk.",
        "kkkkkkkkkkkkkkkk",
        ".kssssssssssssk.",
        ".kswsswssswsswk.",
        ".kswsswssswsswk.",
        ".kswsskkkksswsk.",
        ".kswsskBBksswsk.",
        ".kswsskBBksswsk.",
        "kkkkkkkkkkkkkkkk",
        "kSSSSSSSSSSSSSSk",
        "kkkkkkkkkkkkkkkk",
        "................",
    )

    val TOWER = sprite(
        "kkk.kkkk.kkk",
        "ksk.kssk.ksk",
        "kskkksskkksk",
        "kssssssssssk",
        "kkkkkkkkkkkk",
        ".kssSsssSsk.",
        ".kssssssssk.",
        ".ksskkkkssk.",
        ".ksskyykssk.",
        ".ksskkkkssk.",
        ".kSsssssssk.",
        ".kssssSsssk.",
        ".ksSsssssSk.",
        ".kssssssssk.",
        ".ksssSssssk.",
        ".kssskkkssk.",
        ".ksskhhhksk.",
        ".ksskhhhksk.",
        ".kkkkkkkkkk.",
    )

    val WALL = sprite(
        "kkkkkkkk",
        "kssksssk",
        "kssksssk",
        "kkkkkkkk",
        "ksssksss",
        "kSssksSs",
        "kkkkkkkk",
    )

    val FORGE = sprite(
        "...........s....",
        "..........s.....",
        "..........kkk...",
        "..........kzk...",
        "...kkkkkkkkzkk..",
        "..kzzzzzzzzzzzk.",
        ".kzzzzzzzzzzzzzk",
        "kkkkkkkkkkkkkkkk",
        ".kSSSSSSSSSSSSk.",
        ".kSkkkkSSkkkkSk.",
        ".kSkoyokSkhhkSk.",
        ".kSkyoykSkhhkSk.",
        ".kSkkkkSSkhhkSk.",
        ".kkkkkkkkkkkkkk.",
        "...ksssk........",
        "....kSk.........",
    )

    val ACADEMY = sprite(
        "................",
        "......kkkk......",
        "....kkttttkk....",
        "..kkttttttttkk..",
        "kkkkkkkkkkkkkkkk",
        ".kwwwwwwwwwwwwk.",
        ".kwkkkkkkkkkkwk.",
        ".kwkGkGGkGkkkwk.",
        ".kwkkGkGGkGkkwk.",
        ".kwkkkkkkkkkkwk.",
        ".kwwwwwkkwwwwwk.",
        ".kwbbwkhhkwbbwk.",
        ".kwwwwkhhkwwwwk.",
        "kkkkkkkkkkkkkkkk",
        "................",
    )

    val CASTLE = sprite(
        "..k.k.k..........k.k.k..",
        "..kkkkk..........kkkkk..",
        "..ksssk....r.....ksssk..",
        "..ksksk....rr....ksksk..",
        "..ksssk....k.....ksssk..",
        "..ksssk.k.k.k.k..ksssk..",
        "..ksssk.kkkkkkk..ksssk..",
        "..ksssk.kssssskkkksssk..",
        "..ksksk.ksskssk..ksksk..",
        "kkksssskksssssskkksssskk",
        "ksksssssssssssssssssskk.",
        "kssssssssssssssssssssssk",
        "ksSsssssssSssssssSsssssk",
        "kssssskkkksssskkkkssssSk",
        "ksssssksyksssssksykssssk",
        "kssSssksykssSssksykssssk",
        "ksssssskkkkkkkkkkssssssk",
        "kssssssskhhhhhhkssSssssk",
        "ksSsssssskhhhhkssssssssk",
        "kssssssskhhhhhhksssssssk",
        "kssssssskhhhhhhksssssSsk",
        "kssssssskhhhhhhksssssssk",
        "kkkkkkkkkkkkkkkkkkkkkkkk",
    )

    val HARBOR = sprite(
        "......k.........",
        "......kw........",
        "......kww.......",
        "......kwww......",
        "......k.........",
        "..kkkkkkkkkkk...",
        "..krrrrrrrrrk...",
        "...kBBBBBBBk....",
        "....kkkkkkk.....",
        "hhhhhhhh........",
        "mBmBmBmB........",
        ".k...k..........",
    )

    val TREE = sprite(
        "...kkkk...",
        "..kGGgGk..",
        ".kGgGGGGk.",
        "kGGGGgGGGk",
        "kGgGGGGGGk",
        "kGGGGGgGGk",
        ".kGGgGGGk.",
        "..kkBBkk..",
        "....Bm....",
        "....Bm....",
        "...kmmk...",
    )

    val CAMPFIRE = sprite(
        "...y....",
        "..yoy...",
        "..oryo..",
        ".orrro..",
        ".kBmBk..",
        "kmBkBmk.",
    )

    val COIN = sprite(
        "..kkk..",
        ".kyyyk.",
        "kyywyyk",
        "kyyyoyk",
        "kyyyoyk",
        ".kyook.",
        "..kkk..",
    )

    val HEART = sprite(
        ".kk.kk.",
        "krrkrrk",
        "krwrrrk",
        "krrrrrk",
        ".krrrk.",
        "..krk..",
        "...k...",
    )

    val HEART_EMPTY = sprite(
        ".kk.kk.",
        "kzzkzzk",
        "kzzzzzk",
        "kzzzzzk",
        ".kzzzk.",
        "..kzk..",
        "...k...",
    )

    // ----------------------------------------------------------------- monster

    val DRAGON = sprite(
        "..............kk..........",
        ".............krrk.........",
        "............krrrrk........",
        "...........krrrrrrk.......",
        "..kkk.....krrrdrrrrk......",
        ".kryrk...krrrddrrrrrk.....",
        "krrrrrk.krrrrdrrrrrrrk....",
        "kwrrrrrkrrrrrrrrrrrrrrk...",
        ".kkkrrrrrrrrrrrrrrrrrrrk..",
        "....krrrooooorrrrrrrrrrrk.",
        "....krroooooooorrrrrrkkrrk",
        ".....krooooooorrrrrrk..krk",
        "......kroooorrrrrrrk....kk",
        ".......krrkkkkrrkrk.......",
        ".......krk....krkrk.......",
        "......kkk....kkk.kk.......",
    )

    val GOLEM = sprite(
        "....kkkkkkkk....",
        "...kSSSSSSSSk...",
        "...kSkySSykSk...",
        "...kSSSSSSSSk...",
        "...kSSkkkkSSk...",
        ".kkkkkkkkkkkkkk.",
        "kSSSkssssssksSSk",
        "kSSSksSssssksSSk",
        "kSSSkssssSsksSSk",
        "kSSkkssssssskkSk",
        ".kk.kssSsssk.kk.",
        "....kssssssk....",
        "....kSSkkSSk....",
        "....kSSk.kSSk...",
        "...kkkkk.kkkkk..",
    )

    val KRAKEN = sprite(
        ".....kkkkkk.....",
        "....kppppppk....",
        "...kppppppppk...",
        "...kpwkppwkpk...",
        "...kpkkppkkpk...",
        "...kppppppppk...",
        "....kppddppk....",
        "..kkpkpkkpkpkk..",
        ".kpk.kp..pk.kpk.",
        ".kpk.kp..pk.kpk.",
        "..kpk.kp.kp.kpk.",
        "..kpk.kp.kpkpk..",
        "...kk..kk.kkk...",
        "cbcbcbcbcbcbcbcb",
        "bcbcbcbcbcbcbcbc",
    )

    val VIRUS = sprite(
        "...g..g..g...",
        "....kkkkk....",
        "g.kkGGGGGkk.g",
        ".kGGGGGGGGGk.",
        ".kGkkGGGkkGk.",
        "gkGkyGGGkyGkg",
        ".kGGGGkGGGGk.",
        ".kGGkGkGkGGk.",
        ".kGGGGGGGGGk.",
        "g.kkGGGGGkk.g",
        "....kkkkk....",
        "...g..g..g...",
    )

    // ----------------------------------------------------------------- karakter

    val PERSON = template(
        "..1111..",
        ".111111.",
        "..ffff..",
        "..fkfk..",
        "..fFff..",
        ".222222.",
        "f224222f",
        "f222222f",
        ".222222.",
        "..3..3..",
        "..3..3..",
        "..k..k..",
    )

    val PERSON_WIDE_HAT = template(
        "........",
        "..1111..",
        "11111111",
        "..ffff..",
        "..fkfk..",
        ".222222.",
        "f224222f",
        "f222222f",
        ".222222.",
        "..3..3..",
        "..3..3..",
        "..k..k..",
    )

    val PERSON_TALL_HAT = template(
        "...11...",
        "..1141..",
        ".111111.",
        "..ffff..",
        "..fkfk..",
        "..ffff..",
        ".222222.",
        "f224222f",
        "f222222f",
        ".222222.",
        ".222222.",
        ".kk..kk.",
    )

    // ----------------------------------------------------------------- quest theme (header, nav icons, logo)

    /** The app logo: a knight's shield with a </> emblem and a sword. Same art as the launcher icon. */
    val EMBLEM = sprite(
        ".......ss.......",
        "......swws......",
        "......swws......",
        "......swws......",
        ".kkkkkkkkkkkkkk.",
        ".kyyyyyyyyyyyyk.",
        ".kybbbbbbbbbbyk.",
        ".kybbybbbbybbyk.",
        ".kybybbbbbbybyk.",
        ".kyybbbbbbbbyyk.",
        ".kybybbbbbbybyk.",
        ".kybbybbbbybbyk.",
        "..kyybbbbbbyyk..",
        "...kyybbbbyyk...",
        "....kyybbyyk....",
        ".....kyyyyk.....",
        "......kkkk......",
        "....yyyyyyyy....",
        ".......mm.......",
        ".......mm.......",
        "......yyyy......",
    )

    val KNIGHT = sprite(
        "....rr....",
        "...ssss...",
        "..ssssss..",
        "..skkkks..",
        "..ssssss..",
        ".bb.SSSS.w",
        "byybSSSS.w",
        "byybSSSSfw",
        "bybbSSSS.k",
        ".bb.SSSS..",
        "....z..z..",
        "....z..z..",
        "...kk.kk..",
    )

    val ICON_HOME = sprite(
        ".....kk.....",
        "....krrk....",
        "...krrrrk...",
        "..krrrrrrk..",
        ".krrrrrrrrk.",
        "kkkkkkkkkkkk",
        ".kwwwwwwwwk.",
        ".kwkkwwhhwk.",
        ".kwkkwwhhwk.",
        ".kwwwwwhhwk.",
        ".kwwwwwhhwk.",
        ".kkkkkkkkkk.",
    )

    val ICON_CASTLE = sprite(
        "kk.kk..kk.kk",
        "kkkkk..kkkkk",
        "ksssk..ksssk",
        "ksksk..ksksk",
        "ksssskkssssk",
        "kssssssssssk",
        "kssssssssssk",
        "ksssskkssssk",
        "kssskhhksssk",
        "kssskhhksssk",
        "kssskhhksssk",
        "kkkkkkkkkkkk",
    )

    val ICON_POTION = sprite(
        "....kkkk....",
        "....kBBk....",
        "....kCCk....",
        "....kCCk....",
        "....kCCk....",
        "...kCCCCk...",
        "..kCCwCCCk..",
        ".kggggggggk.",
        ".kgGggggGgk.",
        ".kggggGgggk.",
        "..kggggggk..",
        "...kkkkkk...",
    )

    val ICON_CROWN = sprite(
        "............",
        "............",
        ".y...yy...y.",
        ".yy..yy..yy.",
        ".yyy.yy.yyy.",
        ".yyyyyyyyyy.",
        ".yyryyyyryy.",
        ".yyyyyyyyyy.",
        ".hhhhhhhhhh.",
        "............",
        "............",
        "............",
    )

    val ICON_SCROLL = sprite(
        ".kkkkkkkkk..",
        "kFfffffffFk.",
        ".kfkkkkkfk..",
        ".kfffffffk..",
        ".kfkkkkkfk..",
        ".kfffffffk..",
        ".kfkkkkffk..",
        ".kfffffffk..",
        ".kfffffffkk.",
        "kFfffffffFk.",
        ".kkkkkkkkk..",
        "............",
    )
}
