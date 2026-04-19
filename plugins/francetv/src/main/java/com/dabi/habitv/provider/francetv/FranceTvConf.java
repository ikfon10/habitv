package com.dabi.habitv.provider.francetv;

import com.dabi.habitv.framework.FrameworkConf;

public interface FranceTvConf {

    String NAME = "francetv";

    String EXTENSION = FrameworkConf.MP4;

    String BASE_URL = "https://www.france.tv";

    String API_FRONT_BASE_URL = "https://api-front.yatta.francetv.fr";
    /** France Télévisions linear channels (France 2, 3, …) — same catalogue as {@link #BASE_URL}. */
    String CHANNELS_ENDPOINT = API_FRONT_BASE_URL + "/standard/publish/channels/";
    /** Partner outlets (Arte, TV5 Monde, France 24, INA, LCP, Public Sénat, …), same programs URL pattern. */
    String PARTNERS_ENDPOINT = API_FRONT_BASE_URL + "/standard/publish/partners/";
    /** Paginated programs list per channel; use with size/page to fetch the full programme line-up. */
    String PROGRAMS_ENDPOINT_TEMPLATE =
            API_FRONT_BASE_URL + "/standard/publish/channels/%s/programs/?size=%d&page=%d";
    String CONTENTS_ENDPOINT_TEMPLATE =
            API_FRONT_BASE_URL + "/standard/publish/taxonomies/%s/contents/?size=%d&page=%d&filter=%s";
    String CONTENTS_FILTER = "with-no-vod,only-visible,only-replay";

    String K7_ENDPOINT_TEMPLATE =
            "https://k7.ftven.fr/videos/%s?country_code=FR&device_type=desktop&browser=chrome&version=120"
                    + "&domain=www.france.tv&device=computer&os=windows";
}
