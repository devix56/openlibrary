package de.hda.stdalacro.openlibrary.common;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class AppProperties {

    @Value("${APP_USING_REST:true}")
    private boolean usingREST;

    @Value("${APP_USING_HYBRID:false}")
    private boolean usingHybrid;
}
