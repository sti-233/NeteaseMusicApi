package LocalSever.NeteaseMusicApi

import org.apache.commons.cli.*
import java.io.PrintWriter

import LocalSever.NeteaseMusicApi.logic.network.MusicNetwork

class Main {
    val debug = false

    private val options = Options().apply {
        addOption("v", "version", false, "版本信息")
    }
    
    fun parse(args: Array<String>) {
        val parser = DefaultParser()
        
        try {
            if (args.isNotEmpty() && !args[0].startsWith("-")) {
                val subCommand = args[0]
                val subCommandArgs = args.copyOfRange(1, args.size)
                
                when (subCommand) {
                    "searchMusic" -> parseSearchMusic(subCommandArgs)
                    "getLyrics" -> parseGetLyrics(subCommandArgs)
                    "getMusicUrl" -> parseGetMusicUrl(subCommandArgs)
                    "getPlayList" -> parseGetPlayList(subCommandArgs)
                    "getAlbum" -> parseGetAlbum(subCommandArgs)
                    else -> println("unknown command: $subCommand")
                }
            } else {
                val cmd = parser.parse(options, args)
                
                when {
                    cmd.hasOption("version") -> println("LocalSever.NeteaseMusicApi 1.0")
                    else -> println("unknown command: ${args[0]}")
                }
            }
            
        } catch (e: ParseException) {
            println("error: ${e.message}")
        }
    }
    
    private fun parseSearchMusic(args: Array<String>) {
        val searchOptions = Options().apply {
            addOption(null, "keyword", true, "搜索关键词")
            addOption(null, "offset", true, "默认为0")
            addOption(null, "limit", true, "返回结果数量限制，默认为20")
            addOption(null, "cookie", true, "Cookie")
            addOption(null, "prase", true, "是否prase，默认为false")
        }
        
        try {
            val parser = DefaultParser()
            val cmd = parser.parse(searchOptions, args)
            executeSearchMusic(cmd)
        } catch (e: ParseException) {
            println("searchMusic error: ${e.message}")
        }
    }

    private fun parseGetLyrics(args: Array<String>) {
        val getLyricsOptions = Options().apply {
            addOption(null, "id", true, "歌曲ID")
            addOption(null, "cookie", true, "Cookie")
            addOption(null, "prase", true, "是否prase，默认为false")
        }

        try {
            val parser = DefaultParser()
            val cmd = parser.parse(getLyricsOptions, args)
            executeGetLyrics(cmd)
        } catch (e: ParseException) {
            println("getLyrics error: ${e.message}")
        }
    }

    private fun parseGetMusicUrl(args: Array<String>) {
        val getMusicUrlOptions = Options().apply {
            addOption(null, "id", true, "歌曲ID")
            addOption(null, "level", true, "可选值：standard, high, exhigh, lossless, hires")
            addOption(null, "cookie", true, "Cookie")
            addOption(null, "prase", true, "是否prase，默认为false")
        }

        try {
            val parser = DefaultParser()
            val cmd = parser.parse(getMusicUrlOptions, args)
            executeGetMusicUrl(cmd)
        } catch (e: ParseException) {
            println("getMusicUrl error: ${e.message}")
        }
    }

    private fun parseGetPlayList(args: Array<String>) {
        val getPlayListOptions = Options().apply {
            addOption(null, "id", true, "歌单ID")
            addOption(null, "cookie", true, "Cookie")
            addOption(null, "prase", true, "是否prase，默认为false")
        }

        try {
            val parser = DefaultParser()
            val cmd = parser.parse(getPlayListOptions, args)
            executeGetPlayList(cmd)
        } catch (e: ParseException) {
            println("getPlayList error: ${e.message}")
        }
    }

    private fun parseGetAlbum(args: Array<String>) {
        val getAlbumOptions = Options().apply {
            addOption(null, "id", true, "专辑ID")
            addOption(null, "cookie", true, "Cookie")
            addOption(null, "prase", true, "是否prase，默认为false")
        }

        try {
            val parser = DefaultParser()
            val cmd = parser.parse(getAlbumOptions, args)
            executeGetAlbum(cmd)
        } catch (e: ParseException) {
            println("getAlbum error: ${e.message}")
        }
    }
    
    private fun executeSearchMusic(cmd: CommandLine) {
        val keyword = cmd.getOptionValue("keyword")
        val offset = cmd.getOptionValue("offset", "0")
        val limit = cmd.getOptionValue("limit", "20")
        val cookie = cmd.getOptionValue("cookie")
        val prase = cmd.getOptionValue("prase", "false")
        
        if (keyword == null || cookie == null) {
            println("error: keyword or cookie are missing")
            return
        }
        
        if (debug) {
            println("搜索:")
            println("  关键词: $keyword")
            println("  offset: $offset")
            println("  限制数量: $limit")
            println("  Cookie: $cookie")
        }

        val result = MusicNetwork.searchMusic(keyword, offset.toInt(), limit.toInt(), cookie)
        println(if (prase.toBoolean()) MusicNetwork.praseMusic(result) else result)
    }


    private fun executeGetLyrics(cmd: CommandLine) {
        val id = cmd.getOptionValue("id")
        val cookie = cmd.getOptionValue("cookie")
        val prase = cmd.getOptionValue("prase", "false")

        if (id == null || cookie == null) {
            println("error: id or cookie are missing")
            return
        }

        if (debug) {
            println("获取歌词:")
            println("  歌曲ID: $id")
            println("  Cookie: $cookie")
        }

        val result = MusicNetwork.getLyrics(id, cookie)
        println(if (prase.toBoolean()) MusicNetwork.praseLyric(result) else result)
    }

    private fun executeGetMusicUrl(cmd: CommandLine) {
        val id = cmd.getOptionValue("id")
        val level = cmd.getOptionValue("level", "standard")
        val cookie = cmd.getOptionValue("cookie")
        val prase = cmd.getOptionValue("prase", "false")
/*
        "standard" -> ""
        "exhigh" -> "[HQ]"
        "lossless" -> "[SQ]"
        "hires" -> "[HR]"
*/
        if (id == null || cookie == null) {
            println("error: id or cookie are missing")
            return
        }

        if (debug) {
            println("获取音乐URL:")
            println("  歌曲ID: $id")
            println("  Cookie: $cookie")
        }

        val result = MusicNetwork.getMusicUrl(id, level, cookie)
        println(if (prase.toBoolean()) MusicNetwork.praseMusicUrl(result) else result)
    }

    private fun executeGetPlayList(cmd: CommandLine) {
        val id = cmd.getOptionValue("id")
        val cookie = cmd.getOptionValue("cookie")
        val prase = cmd.getOptionValue("prase", "false")

        if (id == null || cookie == null) {
            println("error: id or cookie are missing")
            return
        }

        if (debug) {
            println("获取歌单:")
            println("  歌单ID: $id")
            println("  Cookie: $cookie")
        }

        val result = MusicNetwork.getPlayList(id, cookie)
        println(if (prase.toBoolean()) MusicNetwork.prasePlayList(result) else result)
    }

    private fun executeGetAlbum(cmd: CommandLine) {
        val id = cmd.getOptionValue("id")
        val cookie = cmd.getOptionValue("cookie")
        val prase = cmd.getOptionValue("prase", "false")

        if (id == null || cookie == null) {
            println("error: id or cookie are missing")
            return
        }

        if (debug) {
            println("获取专辑:")
            println("  专辑ID: $id")
            println("  Cookie: $cookie")
        }

        val result = MusicNetwork.getAlbum(id, cookie)
        println(if (prase.toBoolean()) MusicNetwork.praseAlbum(result) else result)
    }
}

fun main(args: Array<String>) {
    Main().parse(args)
}