package de.marcely.bedwars.libraries.com.cryptomorin.xseries.base.annotations;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.ApiStatus.Internal;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.SOURCE)
@Repeatable(XChanges.class)
@Documented
@Internal
public @interface XChange {
   String version();

   String from();

   String to();
}
