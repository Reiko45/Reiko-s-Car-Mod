package com.reiko.cars.headers;

import com.reiko.cars.headers.HeaderPlan.Point;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** The bends in {@link HeaderDesign.Preset}s, for every sort of engine. They were found by {@code tools/headers/Ready.java}, which writes this file. */
final class HeaderReady {
    private HeaderReady() {
    }

    static HeaderPlan plan(HeaderDesign.Preset preset, HeaderLayout layout) {
        return read(CODES[preset.ordinal()][layout.ordinal()], layout);
    }

    /** A plan as {@link #CODES} has it: how wide, whether it's joined in pairs, how long a collector and whether it's for a turbo, and then every point. */
    private static HeaderPlan read(String code, HeaderLayout layout) {
        byte[] bytes = Base64.getUrlDecoder().decode(code);
        List<Point> points = new ArrayList<>();
        for (int i = 2; i < bytes.length; i += 3) {
            points.add(new Point(bytes[i], bytes[i + 1], bytes[i + 2]));
        }
        return new HeaderPlan(layout, (bytes[1] & 1) != 0, bytes[0], (bytes[1] & 2) != 0, bytes[1] >> 2, points);
    }

    private static final String[][] CODES = {
        {"AgQeHPomDQgfHQMZBQYvJhEqFRI", "BAQdG_YmBwsqFwAzFAkfHQYUAwUyIQYlDw0", "AwQeGfMeFPwlIPYuGAIgIPssAQM4FgoxBw4aEyoSBBMsIiE6GhQ", "AgQt-fow-QcuAvk6BQs",
            "BAQoBvIv_vcqAPgb-QctAv8XCAM", "BQQoCfIoBv0eBvgb-QkxB_0y-QkwFwU8DA4", "BAQlDfMnC_wzF_MbDAoU-fsh_Qw5BAE09gY1JBc4IQUW-iMS-RE", "CAQjD_gr-_4vFQE4Cwg"},
        {"AQgvLNwrA_ggL-suL-Y1IDU3Cg8", "Awo3Gtww_e49KfovLeg7JAYq_-wYAjEX-QI", "AwovNe44AfxFE9UmDfc8AR8v9wQuMP0kBOQd-T0SCwVHKBoUGgQ", "AQg28tEzDg4c-Uc6_w0",
            "AwgtDtEZ9_AmBOQC9Q4v80UTBQ4", "BAoP99I7_f89APkgAc86AEIy-AQW8kUZAwQ", "BAo_MOoj9-0k_b0u-f9DA-4RAt4R-DE9-gQxIOQ7KQI3CDA0CvA", "Bwg_BPcg-eExGO40MgA"},
        {"AgQtI_IrBQosIf8dBvw6KfolDww", "BAQjGfYv-QA4IPg3Fgg7LfomDQ0sIQsVAgE", "BAQvIfUrFgIvLf0eGBAnG_ko-_kqMBQzLBEa-SgW-RM1HBw2CAc", "AgQy-Oc1_Qso_fgIDQI",
            "BAQr-OQt-gEgB-wa-PMz_f0XDfk", "BQQj-uUv-vsuAPMU__EzEfg7KQk8HiArJgc", "BQQkDuQwBO4f-_It-QIsDOwW9wgxEP0WCu80GyY6LAs4-S83-RI", "CAQ6Cfsi9v8vJQ42Fvk"},
        {"AwgvGvgtCQAtIwAjBQAlJgk2IAA", "BQguFPozCwEhFfso-_ckJAc8JQobGygSBww", "BQgsE_YvBwUnH_wmAP8mAPEcAwU1LPwoCggtJQ87HQMzJBsgEgU", "Agg2-OYzBP8ZBfUO8xE",
            "BQgg--00-Ac8BAMs__EyBCs6Aws", "Bggp8uckBgcd_O4P9wA4EfU19vs2FiM2Jwc", "BggkDeglBPYxA_IfFAMgDPUT9PYvFvI2AP08HxYxGwE1_yQ4-g4", "CQgt_PY19wYpHvsxDfg"},
        {"AQUiG_sjCwQmGgEtDwQdFh4eDRo", "AwUhHPQoDf0eHfseB_cqFAEtDQcmGR0lDR0", "AwUfFvAdDP0gH_IuDP8iFPwlBQAwFwQvDQgwFw0wDRAkESUlCSA", "AQUk-PYy-_0l_RYuACA",
            "AwUnBfEsAvolA_8u_goiBR8zARc", "BAUoBfcsBAAuCvY2_gAgAAsq_hQrByIxAR8", "BAUlEuMsC_stFug2BfoaAv0qBAYdAwwxAAwg_xYt_hIyCyw3BiY", "BwUpBvUo-fkvBAMu-go"},
        {"AgQtI_A5DgEeFgUiDAomIgwpFQ8", "BAQzHOswCwE4MREyExEdFgkgCgwhIxIpGhA", "BAQtD_Q2AAs4IPctCQgtHvok-f0pEwwuDg8jJBIoGxIdFQ0eDww", "AgQ4998x_gQm9xwW-xc",
            "BAQq9t4z_PYnCP4e-AMwGB87DxI", "BQQd-N0n_wg3IQg4F-wwGQYvGxMcCCYXBRQ", "BAQkBuQg-f05_Oox_gQt7uUnCA8vDwA0CgsmEwoZCgseDiYVFhU", "CAQ6Cfsi8_ktFgkzDQ8"}
    };
}
