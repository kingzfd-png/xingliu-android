package io.xingliu.player;

import java.net.URI;
import java.util.HashSet;
import java.util.Set;

public final class CatalogTest {
    public static void main(String[] args) {
        int[] counts=new int[4];
        Set<String> seen=new HashSet<>();
        for(Catalog.Entry e:Catalog.ENTRIES) {
            Source s=e.source;
            if(!Source.safeUrl(s.url)||!seen.add(s.url)||s.name.isEmpty()||e.detail.isEmpty())
                throw new AssertionError("Invalid catalog entry: "+s.name);
            if(!s.web) {
                String path=URI.create(s.url).getPath();
                if(!path.endsWith(".m3u8")&&!path.endsWith(".mp4"))throw new AssertionError("Invalid video "+s.url);
            }
            counts[s.category]++;
        }
        for(int i:counts)if(i<2)throw new AssertionError("Missing curated category");
        System.out.println("Catalog tests passed: "+seen.size()+" unique entries across 4 categories");
    }
}
