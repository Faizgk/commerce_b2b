package com.amber.gkamber.utils;

public class PageUtil {

    public static int adjustPageNumberInputFromFrontEndForZeroBasedIndexing(int pageNumber){
        return pageNumber - 1;
    }

    public static int adjustPageNumberOutputToFrontEndFromZeroBasedIndexing(int pageNumber){
        return pageNumber + 1;
    }


}
