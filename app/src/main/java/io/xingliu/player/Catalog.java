package io.xingliu.player;

final class Catalog {
    static final class Entry {
        final Source source;
        final String detail;
        Entry(int category, String name, String detail, String url, boolean external) {
            this.source = new Source(name, url, category, external);
            this.detail = detail;
        }
    }
    private static Entry web(int c, String n, String d, String u) {
        return new Entry(c,n,d+" · 官方播放 ↗",u,true);
    }
    private static Entry video(int c, String n, String d, String u) {
        return new Entry(c,n,d+" · 应用内播放",u,false);
    }

    static final Entry[] ENTRIES = {
        web(Source.LIVE,"CCTV-1 综合","央视网 · 直播与节目单","https://tv.cctv.com/live/cctv1/"),
        web(Source.LIVE,"CCTV-6 电影","央视网 · 电影频道直播","https://tv.cctv.com/live/cctv6/"),
        web(Source.LIVE,"CCTV-8 电视剧","央视网 · 电视剧频道直播","https://tv.cctv.com/live/cctv8/"),
        web(Source.LIVE,"广东卫视","广东台荔枝网","https://www.gdtv.cn/TVChannelDetail/45"),
        web(Source.LIVE,"央视直播大全","更多央视频道","https://tv.cctv.com/live/"),
        web(Source.FILM,"1905 电影片库","电影频道 · 支持按免费或会员筛选","https://vip.1905.com/List"),
        web(Source.FILM,"爱奇艺电影","国际版 · 国产与亚洲电影","https://www.iq.com/movie?lang=zh_cn"),
        video(Source.FILM,"大雄兔 Big Buck Bunny","Blender 开放动画 · 约 10 分钟","https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
        video(Source.FILM,"钢铁之泪 Tears of Steel","Blender 开放科幻短片 · 英语","https://test-streams.mux.dev/tos_ismc/main.m3u8"),
        web(Source.SERIES,"央视电视剧片库","国产剧 · 按剧选集","https://tv.cctv.com/yxg/"),
        web(Source.SERIES,"梦中的那片海","央视网 · 全剧选集","https://tv.cctv.com/2023/05/19/VIDAMwU8cEKplsjXmunDl441230519.shtml"),
        web(Source.SERIES,"爱奇艺电视剧","国际版 · 免费与会员剧集","https://www.iq.com/drama?lang=zh_cn"),
        web(Source.SHORT,"生活老好了","央视网 · 微短剧选集","https://tv.cctv.com/2026/11/02/VIDAx3DLeuidt9e4obSztlFO261102.shtml"),
        web(Source.SHORT,"墨韵新生 · 第 1 集","央视频 · 中文竖屏剧","https://m.yangshipin.cn/portrait_video?vid=b000050090n"),
        web(Source.SHORT,"爱奇艺短剧榜","国际版 · 浏览微短剧","https://www.iq.com/wiki/zh_cn/ranking?channel=35&sort=4"),
        video(Source.SHORT,"Caminandes · 第 1 集","Blender 开放动画 · 无对白","https://archive.org/download/Caminandes1LlamaDrama/01_llama_drama_1080p.mp4"),
        video(Source.SHORT,"Caminandes · 第 2 集","Blender 开放动画 · 无对白","https://archive.org/download/Caminandes2GranDillama/02_gran_dillama_1080p.mp4"),
        video(Source.SHORT,"Caminandes · 第 3 集","Blender 开放动画 · 无对白","https://archive.org/download/CaminandesLlamigos/Caminandes_%20Llamigos-1080p.mp4"),
    };
    private Catalog() {}
}
