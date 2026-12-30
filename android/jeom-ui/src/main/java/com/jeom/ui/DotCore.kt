// SPDX-FileCopyrightText: 2026 JEOM UI contributors
// SPDX-License-Identifier: MIT

package com.jeom.ui

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** 점 좌표 목록. 간격 1을 기준으로 x, y를 번갈아 담습니다. */
class Dots {
    var data = FloatArray(64); private set
    var size = 0; private set

    fun add(x: Float, y: Float) {
        if (size + 2 > data.size) data = data.copyOf(data.size * 2)
        data[size++] = x
        data[size++] = y
    }

    fun add(x: Int, y: Int) = add(x.toFloat(), y.toFloat())
}

/** 한 번에 그릴 모양. 웹의 jeom.js와 같은 다섯 가지 상태를 씁니다. */
class DotShape(val w: Int, val h: Int) {
    /** 빈 자리(배경) */
    val off = Dots()

    /** 꺼진 조작 요소. 배경과 3:1 이상 차이 나는 색으로 그립니다. */
    val ctl = Dots()
    val dim = Dots()
    val on = Dots()
    val sky = Dots()
}

/** 글꼴, 아이콘, 그래프 모양 계산. 화면과 무관합니다. */
object DotCore {
    /** 점 지름 / 간격 */
    const val RATIO = 0.72f

    /** 7×11 한글 비트맵(한 글자 10바이트, 가~힣 순서). 뷰가 처음 만들어질 때 채워집니다. */
    @Volatile internal var hangul: ByteArray? = null

    // 5×7. 행 하나 = 32진수 한 자리(5비트)
    private val font = mapOf(
        '0' to "ehjlphe", '1' to "4c4444e", '2' to "eh1248v", '3' to "v2421he", '4' to "26aiv22",
        '5' to "vgu11he", '6' to "68guhhe", '7' to "v124888", '8' to "ehhehhe", '9' to "ehhf12c",
        'A' to "ehhhvhh", 'B' to "uhhuhhu", 'C' to "ehggghe", 'D' to "sihhhis", 'E' to "vgguggv",
        'F' to "vgguggg", 'G' to "ehgnhhf", 'H' to "hhhvhhh", 'I' to "e44444e", 'J' to "72222ic",
        'K' to "hikokih", 'L' to "ggggggv", 'M' to "hrllhhh", 'N' to "hhpljhh", 'O' to "ehhhhhe",
        'P' to "uhhuggg", 'Q' to "ehhhlid", 'R' to "uhhukih", 'S' to "fgge11u", 'T' to "v444444",
        'U' to "hhhhhhe", 'V' to "hhhhha4", 'W' to "hhhllla", 'X' to "hha4ahh", 'Y' to "hhha444",
        'Z' to "v1248gv", '%' to "op248j3", '+' to "044v440", '/' to "01248g0", '?' to "eh12404",
    )
    private val narrow = mapOf(
        ' ' to (3 to "0000000"), ':' to (1 to "0010100"), '.' to (1 to "0000001"),
        ',' to (2 to "0000012"), '-' to (3 to "0007000"), '°' to (3 to "7570000"),
        '!' to (1 to "1111101"), '\'' to (1 to "1100000"), '·' to (1 to "0001000"),
    )

    /** 9×9 아이콘 이름 → 16진수 27자리 */
    val icons: Map<String, String> = mapOf(
        "home" to "0100280440821010820920920fe",
        "search" to "070088104104104088074002001",
        "bell" to "01007c0820820820821ff000038",
        "heart" to "0000c61ef1ff1ff0fe07c038010",
        "play" to "0800e00f80fe0ff0fe0f80e0080",
        "pause" to "0000ee0ee0ee0ee0ee0ee0ee000",
        "plus" to "0000100100100fe010010010000",
        "minus" to "0000000000000fe000000000000",
        "check" to "000001002104088050020000000",
        "close" to "000082044028010028044082000",
        "arrow" to "0100080040021ff002004008010",
        "sun" to "01008203807c17d07c038082010",
        "rain" to "0380440821010fe000092000048",
        "moon" to "0380600c00c00c00e107e03c000",
        "music" to "03f0210210210210e71ef0c6000",
        "wifi" to "00007c082139044000010000000",
        "battery" to "0001fe10217b17b17b1021fe000",
        "user" to "03804404403800007c082101101",
        "settings" to "00006019f06000000c1f300c000",
        "alert" to "0100280280440540920821111ff",
        "camera" to "0000701ff1391451451391ff000",
        "mic" to "0380380380380ba08207c01007c",
        "chart" to "0000060060360361b61b61b6000",
        "star" to "0100100381ff0fe07c07c0c6082",
        "calendar" to "0821ff1011ff1011551011511ff",
        "mail" to "0001ff1831451291111011ff000",
        "lock" to "07c0820821ff1011111111011ff",
        "trash" to "0381ff0000fe0aa0aa0aa0aa0fe",
        "download" to "0100100100920540380100001ff",
        "share" to "0060060180c00c0018006006000",
        "pin" to "07c082092082044044028010000",
        "eye" to "00000007c08211108207c000000",
        "folder" to "0000f010f1011011011011ff000",
        "phone" to "07c04404404404404404405407c",
        "refresh" to "07d0831071001010011c118217c",
        "up" to "010038054092111010010010010",
        "menu" to "0001ff0000001ff0000001ff000",
        "more" to "0000000000db0db000000000000",
        "down" to "000000101082044028010000000",
        "back" to "008010020040080040020010008",
        "forward" to "020010008004002004008010020",
        "next" to "0820c20e20f20fa0f20e20c2082",
        "prev" to "08208608e09e0be09e08e086082",
        "cloud" to "0000380460c11011010fe000000",
        "snow" to "0100540380921ff092038054010",
        "storm" to "0380460810ff00001803c018010",
        "wind" to "0000180041f80001fe001006000",
        "umbrella" to "01007c0fe1ff010010010050020",
        "drop" to "010010028044082082082044038",
        "temp" to "03802802803803807c0fe0fe07c",
        "fire" to "0100180380bc0de0fe0c6044038",
        "stop" to "0000fe0fe0fe0fe0fe0fe0fe000",
        "record" to "07c08213917d17d17d13908207c",
        "volume" to "0200641e21e91e91e91e2064020",
        "mute" to "0200601e01ea1e41ea1e0060020",
        "image" to "1ff10114110510b1511a11011ff",
        "video" to "0001fc1051071071071051fc000",
        "headphone" to "07c0821011011831c71c7183000",
        "shuffle" to "00000218704a03004a187002000",
        "repeat" to "0040fe1041011011010410fe040",
        "chat" to "0001ff1011551011ff060040000",
        "call" to "1801c01c00c00c006603f01f006",
        "send" to "1801601181061ff106118160180",
        "link" to "0000000ee1011391010ee000000",
        "users" to "0c61291290c60000ee111111000",
        "smile" to "07c08212912910114513908207c",
        "laptop" to "0000fe0820820820820fe0001ff",
        "monitor" to "1ff1011011011011ff01001007c",
        "watch" to "03803807c09209a08207c038038",
        "bluetooth" to "010018054038010038054018010",
        "cpu" to "0540fe1830ba1bb0ba1830fe054",
        "plug" to "0440440fe082082044038010010",
        "bulb" to "07c082082082044028038000038",
        "key" to "0000000e011011f1120e2000000",
        "speaker" to "0fe0920820ba0c60d60c60ba0fe",
        "printer" to "07c0441ff1011051ff04404407c",
        "game" to "0000fe1211751211390c6000000",
        "keyboard" to "0000001ff1551011551391ff000",
        "car" to "00007c0820821ff1451ff0c6000",
        "bus" to "0fe1011ff1111111ff1451ff0c6",
        "train" to "07c0fe0920920fe0c60fe044082",
        "plane" to "01001003807c1ff010010038044",
        "flag" to "0fe0fc0f80fc0fe080080080080",
        "compass" to "07c08210511913913114108207c",
        "building" to "0fe0820aa0820aa0820920921ff",
        "store" to "0fe1ff1550aa0820ba0aa0aa0fe",
        "cart" to "1800ff08108104207e000066066",
        "bag" to "0380441ff1451011011011011ff",
        "card" to "0001ff1011ff1ff1011611ff000",
        "gift" to "0c60aa1ff1111ff0920920920fe",
        "coffee" to "0480480001fc107105107088070",
        "food" to "1531551551f5047041041041041",
        "pill" to "0000000fe1f11f11f10fe000000",
        "dumbbell" to "0000000821831ff183082000000",
        "bed" to "00010010016017f1ff101101000",
        "book" to "0001c71291111111111d7038000",
        "tree" to "01003807c03807c0fe1ff010010",
        "leaf" to "0070190210490520620440b8100",
        "cat" to "10118317d10114510111108207c",
        "clock" to "07c09211111111d10110108207c",
        "alarm" to "18317d08211111111910108217d",
        "timer" to "1ff0820fe07c0380540ba0fe1ff",
        "edit" to "00200700e0140280500a00c0100",
        "copy" to "07f0411fd1051051051071041fc",
        "save" to "1fe14917910117d1451451451ff",
        "filter" to "1ff101082044028028028030020",
        "upload" to "0100380540920100100100001ff",
        "undo" to "0400801fc08204100100100207c",
        "open" to "1ef1031051091101011011011ff",
        "expand" to "1c71011010000000001011011c7",
        "collapse" to "0440441c70000000001c7044044",
        "scan" to "1c71011010001ff0001011011c7",
        "arrow-left" to "0100200400801ff080040020010",
        "arrow-down" to "010010010010111092054038010",
        "eye-off" to "10008007c0a211108a07c002001",
        "unlock" to "07c0800801ff1011111111011ff",
        "info" to "07c09210113111111113908207c",
        "help" to "07c08213110911110111108207c",
        "code" to "000000044092111092044000000",
        "terminal" to "1ff10114112111112114d1011ff",
        "file" to "0f808c08a08e0820ba0820ba0fe",
        "qr" to "1d71451d70001550281c51521cb",
        "grid" to "1ef1291291ef0001ef1291291ef",
        "list" to "0001bf0000001bf0000001bf000",
        "bookmark" to "0fe0820820820820820920aa0c6",
        "tag" to "1f0108144102101082044028010",
        "trophy" to "0fe1c71451c704403801001007c",
        "globe" to "07c0921291ff1291ff12909207c",
        "zap" to "01c0380700fe01c038070060040",
        "shield" to "1ff101105109151121082044038",
        "like" to "0180140241e71411411411421fe",
        "ai" to "0100fe10114510117d1010fe000",
        "sparkle" to "0200220770fa1fc0f8070020020",
        "up-small" to "000000010028044082101000000",
        "sunrise" to "00001008203807c17d0001ff07c",
        "moon-star" to "0720c71821801801820c607c000",
        "rainbow" to "00007c082139145155155000000",
        "fog" to "0001fc00007f0001fc00007f000",
        "tornado" to "1ff0000fe00007c00001c000010",
        "mountain" to "01002804406c0aa0821011ff000",
        "wave" to "0000c61290100c6129010000000",
        "flower" to "0380440d61390d6044038010070",
        "sprout" to "0001831450aa06c0100100100fe",
        "cactus" to "0100381391391bb0fe0380380fe",
        "dog" to "0fe1831ab1831bb0920ba044038",
        "bird" to "0700881a808908708104203c028",
        "fish" to "000079085123103085079000000",
        "rabbit" to "0c60aa0aa0aa0440aa09208207c",
        "bug" to "08204407c1550d61550540ba101",
        "paw" to "06c06c1011bb07c0fe0fe06c000",
        "planet" to "00307d0821051191610c217c180",
        "rewind" to "0000110330770ff077033011000",
        "fast-forward" to "0001101981dc1fe1dc198110000",
        "album" to "07c08a1051391291391410a207c",
        "radio" to "0060180601ff1051711751011ff",
        "podcast" to "07c082139145155038010010038",
        "playlist" to "1f00001f30041c400401c01c000",
        "equalizer" to "0920920ba0921d2097092092000",
        "soundwave" to "000010054054155054054010000",
        "mic-off" to "0e00ea0e40ea1500e00400e0000",
        "film" to "1ff1451c71451ff1451c71451ff",
        "photos" to "07f0411fd10512715418c1fc000",
        "tv" to "0440281ff1011011011011ff082",
        "subtitles" to "0001ff10110117510115d1ff000",
        "cast" to "1ff1010011c1021191051157000",
        "palette" to "07c08212910114210c148084078",
        "sad" to "07c08214514510113914508207c",
        "wink" to "07c08214114d10114513908207c",
        "surprise" to "07c08214510113912913908207c",
        "hand" to "0280aa0aa0aa0fe0fe0fe07c038",
        "at" to "07c08213514d14514d13608007c",
        "hash" to "0440441ff0440440441ff044044",
        "quote" to "0000000660880ee0ee0ee000000",
        "translate" to "0c01201e012001d005007009011",
        "megaphone" to "00601a1e21031031e205a046060",
        "chats" to "1f810810f1b90a102103b002000",
        "call-end" to "0000000fe1ff1c71c7000000000",
        "bell-off" to "1100b804406405408c1fe032001",
        "mail-open" to "01006c1831451291111011ff000",
        "user-plus" to "07008808a0770020f8104104000",
        "crown" to "0001111291ab1451011011ff000",
        "ghost" to "07c0821291291011011011550aa",
        "tablet" to "0fe0820820820820820820920fe",
        "mouse" to "07c0920920fe08208208208207c",
        "usb" to "07c05407c0fe0820820820820fe",
        "router" to "0820820820821ff1011511ff082",
        "database" to "0fe1011ff1011011ff1011010fe",
        "battery-low" to "0001fe1031431431431031fe000",
        "remote" to "07c04405404405404405404407c",
        "cctv" to "0001f810e10e1f80400c0180000",
        "vacuum" to "07c08213912913910117d08207c",
        "fridge" to "0fe0820a20fe0a20a20820fe044",
        "washer" to "1ff1651ff1391451551451391ff",
        "aircon" to "0001ff10117d1ff000092124000",
        "fan" to "07c0a212d11116908a07c01007c",
        "lamp" to "07c0440821011ff01001001007c",
        "door" to "0fe08208208208a0820820821ff",
        "sofa" to "0000fe0821c714517d1011ff082",
        "taxi" to "03807c0821011ff1451ff082000",
        "truck" to "0001f810810e1091091ff0c60c6",
        "ship" to "01007c0541ff1010820fe0001b6",
        "rocket" to "0100280440540440c61451d7028",
        "steering" to "07c0821011391ef13911109207c",
        "fuel" to "0f808a0890f908d08b0880881fc",
        "parking" to "1ff1011791451791411411011ff",
        "traffic" to "07c07c07c04405404407c010010",
        "road" to "028028054044054082092101111",
        "bridge" to "0000440ee1551ff044044044000",
        "map" to "0001c71391291291291c7038000",
        "route" to "0c01200c004007c004006009006",
        "navigate" to "00300f03d0f21e2014014018010",
        "ticket" to "0001ff1210820a20821211ff000",
        "luggage" to "0380280fe0aa0aa0aa0aa0fe044",
        "tent" to "0100280280540540aa0aa1ff000",
        "anchor" to "03802803807c01011119309207c",
        "school" to "0180100380441d71011551551ff",
        "bank" to "01007c1ff0aa0aa0aa0aa0001ff",
        "factory" to "0c00c00c90db1ff1011551011ff",
        "castle" to "1551ff0820820920aa0aa0aa1ff",
        "apple" to "00c0100ee101101101082044038",
        "egg" to "03804408208210110110108207c",
        "bread" to "0060090150290520a41481100e0",
        "cheese" to "00001c0621811ff1611651011ff",
        "pizza" to "1ff1010b20b2044054028028010",
        "burger" to "07c0aa1011ff0001ff1010fe000",
        "noodle" to "00500a0140001ff101082044038",
        "cake" to "0100100000fe0aa0fe0821ff000",
        "icecream" to "0380440820820fe054028028010",
        "candy" to "00018317d0c60920c617d183000",
        "water" to "0060080fe0920fe08204404407c",
        "bottle" to "0380380280440820ba0ba0820fe",
        "beer" to "0b40fc0870ad0ad0ad0af0840fc",
        "wine" to "0fe0820fe0fe07c01001001007c",
        "pulse" to "0000200200501d7014008008000",
        "medical" to "07c0441c71011011011c704407c",
        "hospital" to "0fe0920ba0920820ba0aa0aa1ff",
        "tooth" to "0c61391011010820920aa0aa044",
        "scale" to "1ff17d1551391011011011011ff",
        "sleep" to "00f00200400f1c00400801c0000",
        "run" to "00c00c0780b00380240c4102000",
        "shoe" to "0001801601181061011ff0fe000",
        "bike" to "0000c604407c0d61291290c6000",
        "swim" to "00007000b0130700001b6049000",
        "soccer" to "07c08211113917d13910108207c",
        "basketball" to "07c0921931551ff15519309207c",
        "target" to "07c08213914515514513908207c",
        "medal" to "1450aa0540380440920ba044038",
        "wallet" to "0fc1021fe10210f10d10f1021fe",
        "coin" to "07c08210115517d12910108207c",
        "receipt" to "0fe0820ba0820ba0820820d60aa",
        "calculator" to "0fe0ba0ba0820aa0820aa0820fe",
        "box" to "1ff1111111ff1011011611011ff",
        "basket" to "0280440821ff1010aa0aa08207c",
        "shirt" to "0440ba1011011830820820820fe",
        "glasses" to "0001011011831ef1391290c6000",
        "diamond" to "07c0aa1ff0aa092054038010000",
        "bath" to "0c01201001001ff1011010fe082",
        "broom" to "0020040080100700f80ac1581b0",
        "pot" to "0440ee06c0100fe08204404407c",
        "candle" to "01002803801007c0440440440fe",
        "balloon" to "078084084084048030020010020",
        "baby" to "01007c08212910111108207c000",
        "puzzle" to "0600601fc1071071041041fc000",
        "dice" to "1ff1011451011111011451011ff",
        "scissors" to "1010820440280100ee1291290c6",
        "hammer" to "07e0fe0fe07c010010010010010",
        "wrench" to "0821831830fe07c038038038038",
        "move" to "0100380100921ff092010038010",
        "rotate" to "03a04608e080082082044038000",
        "crop" to "0400401fe04204204207f002002",
        "swap" to "0400801ff0000001ff002004000",
        "sort" to "0440e415404404404405504e044",
        "clipboard" to "0380c60ba0820ba0820ba0820fe",
        "wand" to "0050821c5088010022047082100",
        "eraser" to "00c0120210620941080900601ff",
        "tap" to "0400a00a00bc0aa18210208207c",
        "check-circle" to "07c08210310514913110108207c",
        "login" to "01f0010210111f901102100101f",
        "logout" to "1f010010410213f1021041001f0",
        "power" to "01005409211110110108207c000",
        "up-right" to "00007e00200600a012022040080",
        "return" to "0010010010410811ff080040000",
        "drag" to "00006c06c00006c06c00006c06c",
        "file-text" to "0fc0860820ba0820ba0820820fe",
        "folder-plus" to "1e013f1011111391111011ff000",
        "archive" to "1ff1011ff0820ba0820820fe000",
        "paperclip" to "01c02205205205205204c040038",
        "layers" to "01006c18306c1110c6038000000",
        "table" to "1ff1211ff1211211ff1211211ff",
        "pie" to "07409611711011f10110108207c",
        "trend" to "00000f0030450a81100001ff000",
        "trend-down" to "0001100a804500300f0001ff000",
        "branch" to "0c60c60440480700400c00c0000",
        "server" to "1ff1411011ff0001ff1411011ff",
        "briefcase" to "0380281ff1011111ef1011011ff",
        "cap" to "01007c1ff07c045045039000000",
        "password" to "0001ff1011551011ff000000000",
        "fingerprint" to "07c082139145155055154052090",
        "face-id" to "183101044044010000145139183",
        "dislike" to "1fe1421411411411e7024014018",
        "redo" to "00400207f08210410010008007c",
        "zoom-in" to "070088124174124088074002001",
        "zoom-out" to "070088104174104088074002001",
    )

    private fun isHangul(c: Char) = c in '\uAC00'..'\uD7A3'

    /** 배치된 글자. dots는 x, y, 글자번호를 차례로 담습니다. */
    private class Laid(val w: Int, val h: Int, val dots: IntArray)

    private fun lay(text: String): Laid {
        val bitmap = hangul
        val tall = bitmap != null && text.any { isHangul(it) }
        val dy = if (tall) 2 else 0
        val out = ArrayList<Int>()
        var x = 0
        text.forEachIndexed { index, c ->
            if (bitmap != null && isHangul(c)) {
                val base = (c.code - 0xAC00) * 10
                for (b in 0 until 77) {
                    if ((bitmap[base + (b shr 3)].toInt() shr (7 - (b and 7))) and 1 == 1) {
                        out.add(x + b % 7); out.add(b / 7); out.add(index)
                    }
                }
                x += 8
            } else {
                val (w, rows) = narrow[c] ?: (5 to (font[c.uppercaseChar()] ?: font.getValue('?')))
                for (r in 0 until 7) {
                    val bits = Character.digit(rows[r], 32)
                    for (k in 0 until w) if ((bits shr (w - 1 - k)) and 1 == 1) {
                        out.add(x + k); out.add(r + dy); out.add(index)
                    }
                }
                x += w + 1
            }
        }
        return Laid(max(0, x - 1), if (tall) 11 else 7, out.toIntArray())
    }

    /**
     * 글자열을 점으로 바꿉니다.
     * @param mark 하늘색으로 칠할 글자 범위
     * @param grid 꺼진 점까지 담을지
     */
    fun text(text: String, mark: IntRange? = null, grid: Boolean = false): DotShape = change(text, text, 1f, mark, grid)

    /** old에서 text로 넘어가는 중간 모습. 바뀐 글자만 위에서 아래로 바뀝니다. fraction 0~1 */
    fun change(old: String, text: String, fraction: Float, mark: IntRange? = null, grid: Boolean = false): DotShape {
        val next = lay(text)
        val before = if (fraction >= 1f || old == text) null else lay(old)
        val shape = DotShape(next.w, next.h)
        val used = if (grid) BooleanArray(next.w * next.h) else null
        fun put(x: Int, y: Int, index: Int) {
            (if (mark != null && index in mark) shape.sky else shape.on).add(x, y)
            used?.set(y * next.w + x, true)
        }
        val sweep = if (before == null || before.h != next.h) next.h else (fraction * (next.h + 1)).toInt()
        val aligned = before != null && before.w == next.w && old.length == text.length
        fun kept(index: Int) = aligned && old[index] == text[index]
        for (k in next.dots.indices step 3) {
            if (next.dots[k + 1] < sweep || kept(next.dots[k + 2])) put(next.dots[k], next.dots[k + 1], next.dots[k + 2])
        }
        if (before != null && before.h == next.h) for (k in before.dots.indices step 3) {
            if (before.dots[k + 1] > sweep && before.dots[k] < next.w && !kept(before.dots[k + 2])) put(before.dots[k], before.dots[k + 1], before.dots[k + 2])
        }
        if (used != null) for (y in 0 until next.h) for (x in 0 until next.w) if (!used[y * next.w + x]) shape.off.add(x, y)
        return shape
    }

    /** 작은 아이콘의 점 비율. 속이 찬 그림은 점을 붙여 회색으로 보이지 않게 합니다. */
    fun smallRatio(name: String) = if (name in solid) 1.15f else 0.92f
    private val solid = setOf("play", "pause", "stop", "next", "prev", "rewind", "fast-forward", "heart", "star")

    fun icon(name: String, accent: Boolean = false): DotShape {
        val shape = DotShape(9, 9)
        val rows = icons[name] ?: return shape
        val out = if (accent) shape.sky else shape.on
        for (r in 0 until 9) {
            val bits = rows.substring(r * 3, r * 3 + 3).toInt(16)
            for (c in 0 until 9) if ((bits shr (8 - c)) and 1 == 1) out.add(c, r)
        }
        return shape
    }

    fun bars(values: FloatArray, rows: Int, bar: Int = 1, gap: Int = 0, mark: Int = -1, maxValue: Float = 0f): DotShape {
        val top = if (maxValue > 0f) maxValue else max(1f, values.maxOrNull() ?: 1f)
        val shape = DotShape(max(0, values.size * (bar + gap) - gap), rows)
        values.forEachIndexed { i, v ->
            var fill = (v / top * rows).roundToInt().coerceIn(0, rows)
            if (v > 0f && fill == 0) fill = 1
            for (y in 0 until rows) for (c in 0 until bar) {
                val out = if (y >= fill) shape.off else if (i == mark) shape.sky else shape.on
                out.add(i * (bar + gap) + c, rows - 1 - y)
            }
        }
        return shape
    }

    fun meter(value: Float, maxValue: Float, cols: Int, rows: Int): DotShape {
        val fill = (value / maxValue * cols).roundToInt().coerceIn(0, cols)
        val shape = DotShape(cols, rows)
        for (y in 0 until rows) for (x in 0 until cols) {
            (if (x < fill - 1) shape.on else if (x == fill - 1) shape.sky else shape.off).add(x, y)
        }
        return shape
    }

    fun line(values: FloatArray, rows: Int, low: Float? = null, high: Float? = null): DotShape {
        val shape = DotShape(values.size, rows)
        if (values.isEmpty()) return shape
        val lo = low ?: values.min()
        val hi = high ?: values.max()
        val span = if (hi - lo == 0f) 1f else hi - lo
        val used = BooleanArray(values.size * rows)
        var previous = -1
        values.forEachIndexed { x, v ->
            val y = ((1 - (v - lo) / span) * (rows - 1)).roundToInt().coerceIn(0, rows - 1)
            if (previous >= 0) for (k in min(previous, y) + 1 until max(previous, y)) {
                shape.dim.add(x, k)
                used[k * values.size + x] = true
            }
            (if (x == values.lastIndex) shape.sky else shape.on).add(x, y)
            used[y * values.size + x] = true
            previous = y
        }
        for (y in 0 until rows) for (x in values.indices) if (!used[y * values.size + x]) shape.off.add(x, y)
        return shape
    }

    fun ring(value: Float, maxValue: Float, count: Int, radius: Int): DotShape {
        val fill = ((value / maxValue).coerceIn(0f, 1f) * count).roundToInt()
        val shape = DotShape(radius * 2 + 1, radius * 2 + 1)
        for (i in 0 until count) {
            val a = i.toDouble() / count * PI * 2 - PI / 2
            val out = if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.off
            out.add((radius + cos(a) * radius).toFloat(), (radius + sin(a) * radius).toFloat())
        }
        return shape
    }

    /** -1 빈칸, 0 꺼짐, 1 흐림, 2 켜짐 */
    fun heat(levels: IntArray, cols: Int, mark: Int = -1): DotShape {
        val shape = DotShape(cols, (levels.size + cols - 1) / cols)
        levels.forEachIndexed { i, v ->
            if (v >= 0) {
                val out = if (i == mark) shape.sky else if (v >= 2) shape.on else if (v == 1) shape.dim else shape.off
                out.add(i % cols, i / cols)
            }
        }
        return shape
    }

    /** 9×5 스위치. at은 손잡이 위치 0~4 (움직이는 중간 모습) */
    fun knob(on: Boolean, at: Int = if (on) 4 else 0): DotShape {
        val shape = DotShape(9, 5)
        for (y in 0 until 5) for (x in 0 until 9) {
            val c = x - at
            if (c in 0..4 && (c % 4 != 0 || y % 4 != 0)) (if (on) shape.sky else shape.on).add(x, y)
            else if (x % 8 != 0 || y % 4 != 0) (if (on) shape.dim else shape.ctl).add(x, y)
        }
        return shape
    }

    fun slider(fraction: Float, cols: Int): DotShape = range(-1, (fraction.coerceIn(0f, 1f) * (cols - 1)).roundToInt(), cols)

    /** 범위 슬라이더. low가 -1이면 손잡이 하나짜리 */
    fun range(low: Int, high: Int, cols: Int): DotShape {
        val shape = DotShape(cols, 5)
        for (x in 0 until cols) {
            if (x == low || x == high) {
                for (y in 0 until 5) shape.sky.add(x, y)
            } else {
                (if (x in low..high) shape.on else shape.ctl).add(x, 2)
            }
        }
        return shape
    }

    fun loader(frame: Int): DotShape {
        val shape = DotShape(5, 5)
        for (y in 0 until 5) for (x in 0 until 5) {
            val out = when ((frame - x - y + 18) % 9) { 0 -> shape.sky; 1 -> shape.on; 2 -> shape.dim; else -> shape.off }
            out.add(x, y)
        }
        return shape
    }

    /** 계기판: 아래가 열린 240° 호 */
    fun gauge(value: Float, maxValue: Float, count: Int, radius: Int): DotShape {
        val fill = ((value / maxValue).coerceIn(0f, 1f) * count).roundToInt()
        val shape = DotShape(radius * 2 + 1, ceil(radius * 1.5).toInt() + 1)
        for (i in 0 until count) {
            val a = (150 + 240.0 * i / (count - 1)) * PI / 180
            val out = if (i < fill - 1) shape.on else if (i == fill - 1) shape.sky else shape.off
            out.add((radius + cos(a) * radius).toFloat(), (radius + sin(a) * radius).toFloat())
            if (i % 5 == 0) shape.dim.add((radius + cos(a) * (radius - 1.6)).toFloat(), (radius + sin(a) * (radius - 1.6)).toFloat())
        }
        return shape
    }

    /** 이름으로 만드는 좌우 대칭 그림. 웹의 jm-avatar와 같은 모양이 나옵니다. */
    fun avatar(name: String, accent: Boolean = false): DotShape {
        val shape = DotShape(7, 7)
        var h = 0x811C9DC5.toInt()
        for (c in name) h = (h xor c.code) * 16777619
        for (y in 0 until 7) for (x in 0 until 4) {
            h = h xor (h shl 13)
            h = h xor (h ushr 17)
            h = h xor (h shl 5)
            val lit = (h.toLong() and 0xFFFFFFFFL) % 100 < 52
            val out = if (!lit) shape.off else if (accent) shape.sky else shape.on
            out.add(x, y)
            if (x < 3) out.add(6 - x, y)
        }
        return shape
    }

    /** 소리 파형. 값은 0~1, played 앞까지 밝게 */
    fun wave(values: FloatArray, rows: Int, played: Int): DotShape {
        val shape = DotShape(values.size, rows)
        val mid = (rows - 1) / 2f
        values.forEachIndexed { x, v ->
            val reach = max(0, (v * mid).roundToInt())
            for (y in 0 until rows) {
                val out = when {
                    abs(y - mid) > reach -> shape.off
                    x == played -> shape.sky
                    x < played -> shape.on
                    else -> shape.dim
                }
                out.add(x, y)
            }
        }
        return shape
    }

    fun rating(iconName: String, value: Int, count: Int): DotShape {
        val shape = DotShape(count * 11 - 2, 9)
        val dots = icon(iconName).on
        for (i in 0 until count) {
            val out = if (i < value) shape.on else shape.ctl
            for (k in 0 until dots.size step 2) out.add(dots.data[k] + i * 11, dots.data[k + 1])
        }
        return shape
    }

    fun pin(count: Int, length: Int): DotShape {
        val shape = DotShape(length * 5 - 2, 3)
        for (i in 0 until length) {
            val out = if (i < count - 1) shape.on else if (i == count - 1) shape.sky else shape.ctl
            for (y in 0 until 3) for (x in 0 until 3) out.add(i * 5 + x, y)
        }
        return shape
    }

    /** 전광판 한 장면. source는 text()로 만든 모양 */
    fun marquee(source: DotShape, cols: Int, shift: Int): DotShape {
        val shape = DotShape(cols, source.h)
        val loop = source.w + cols
        val used = BooleanArray(cols * source.h)
        for (k in 0 until source.on.size step 2) {
            val x = Math.floorMod(source.on.data[k].toInt() - shift, loop)
            val y = source.on.data[k + 1].toInt()
            if (x < cols) {
                shape.on.add(x, y)
                used[y * cols + x] = true
            }
        }
        for (y in 0 until source.h) for (x in 0 until cols) if (!used[y * cols + x]) shape.off.add(x, y)
        return shape
    }

    /** 7×7 체크. 테두리 안에 ✓, round면 라디오(가운데 점) */
    fun check(checked: Boolean, round: Boolean): DotShape {
        val shape = DotShape(7, 7)
        val edge = if (checked) shape.sky else shape.ctl
        for (y in 0 until 7) for (x in 0 until 7) {
            val a = min(x, 6 - x)
            val b = min(y, 6 - y)
            val onEdge = if (round) (a == 1 && b == 1) || (a == 0 && b > 1) || (b == 0 && a > 1) else a == 0 || b == 0
            if (onEdge) edge.add(x, y)
        }
        if (checked && round) {
            for (y in 2..4) for (x in 2..4) shape.on.add(x, y)
        } else if (checked) {
            shape.on.add(1, 3); shape.on.add(2, 4); shape.on.add(3, 3); shape.on.add(4, 2); shape.on.add(5, 1)
        }
        return shape
    }
}
