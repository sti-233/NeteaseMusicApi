package LocalSever.NeteaseMusicApi.logic.network

import LocalSever.NeteaseMusicApi.logic.model.*
import LocalSever.NeteaseMusicApi.logic.utils.AESECBHelper
import LocalSever.NeteaseMusicApi.logic.utils.Decrypt
import LocalSever.NeteaseMusicApi.logic.utils.MD5Helper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object MusicNetwork {
    private val musicService = ServiceCreator.createService<MusicService>()

    fun searchMusic(keyword: String, offset: Int, limit: Int, cookie: String): String {
        val bodyJson =
            "{\"keyword\":\"$keyword\",\"scene\":\"NORMAL\",\"limit\":\"$limit\",\"offset\":\"$offset\",\"needCorrect\":\"true\",\"e_r\":true,\"checkToken\":\"\",\"header\":\"\"}"
        val query =
            "/api/search/song/list/page-36cd479b6b5-$bodyJson-36cd479b6b5-${MD5Helper.calculateMD5("nobody/api/search/song/list/pageuse${bodyJson}md5forencrypt")}"
        val encryptedBody = musicService.searchMusic(AESECBHelper.encrypt(query), cookie)
            .execute().body()!!
        val decryptedJson = AESECBHelper.decrypt(encryptedBody)
        return decryptedJson
    }

    fun praseMusic(decryptedJson: String): List<Music> = Decrypt.decryptSearch(decryptedJson)

    fun getLyrics(id: String, cookie: String): String {
        val bodyJSON =
            "{\"id\":\"$id\",\"lv\":\"-1\",\"tv\":\"-1\",\"rv\":\"-1\",\"yv\":\"-1\",\"e_r\":true,\"header\":\"\"}"
        val query =
            "/api/song/lyric/v1-36cd479b6b5-$bodyJSON-36cd479b6b5-${MD5Helper.calculateMD5("nobody/api/song/lyric/v1use${bodyJSON}md5forencrypt")}"
        return AESECBHelper.decrypt(
            musicService
                .getLyric(AESECBHelper.encrypt(query), cookie)
                .execute().body()!!
        )
    }

    fun praseLyric(decryptedJson: String): Lyric = Decrypt.decryptLytic(decryptedJson)

    fun getMusicUrl(id: String, level: String, cookie: String): String {
        val bodyJSON =
            "{\"ids\":\"[\\\"$id\\\"]\",\"level\":\"$level\",\"immerseType\":\"c51\",\"encodeType\":\"aac\",\"trialMode\":\"-1\",\"e_r\":true,\"header\":\"\"}"
        val query =
            "/api/song/enhance/player/url/v1-36cd479b6b5-$bodyJSON-36cd479b6b5-${MD5Helper.calculateMD5("nobody/api/song/enhance/player/url/v1use${bodyJSON}md5forencrypt")}"
        return AESECBHelper.decrypt(
            musicService
                .getMusic(AESECBHelper.encrypt(query), cookie)
                .execute().body()!!
        )
    }

    fun praseMusicUrl(decryptedJson: String): MusicUrl = Decrypt.decryptMusicUrl(decryptedJson)

    // 后经过测试发现，如要获取完整歌单，必须传 cookie
    fun getPlayList(id: String, cookie: String): String {
        val bodyJSON =
            "{\"id\":\"$id\",\"n\":\"10000\",\"s\":\"0\",\"newStyle\":\"true\",\"e_r\":true,\"checkToken\":\"\",\"header\":\"\"}"
        val query =
            "/api/v6/playlist/detail-36cd479b6b5-$bodyJSON-36cd479b6b5-${MD5Helper.calculateMD5("nobody/api/v6/playlist/detailuse${bodyJSON}md5forencrypt")}"
        return AESECBHelper.decrypt(
            musicService
                .getPlayList(AESECBHelper.encrypt(query), cookie)
                .execute().body()!!
        )
    }

    fun prasePlayList(decryptedJson: String): PlayList = Decrypt.decryptPlayList(decryptedJson)

    fun getAlbum(id: String, cookie: String): String {
        val cacheKey = AESECBHelper.encrypt(
            input = "e_r=true&id=$id",
            outputFormat = AESECBHelper.Format.BASE64,
            secretKey = ")(13daqP@ssw0rd~".toByteArray(Charsets.UTF_8)
        )
        val bodyJSON = "{\"id\":\"$id\",\"e_r\":true,\"cache_key\":\"$cacheKey\",\"header\":\"\"}"
        val query =
            "/api/album/v3/detail-36cd479b6b5-$bodyJSON-36cd479b6b5-${MD5Helper.calculateMD5("nobody/api/album/v3/detailuse${bodyJSON}md5forencrypt")}"
        return AESECBHelper.decrypt(
            musicService.getAlbum(
                body = AESECBHelper.encrypt(query),
                cookie = cookie
            )
                .execute().body()!!
        )
    }

    fun praseAlbum(decryptedJson: String): PlayList = Decrypt.decryptAlbum(decryptedJson)
}