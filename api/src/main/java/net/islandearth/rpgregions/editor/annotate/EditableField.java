package net.islandearth.rpgregions.editor.annotate;

import net.islandearth.rpgregions.utils.XMaterial;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface EditableField {

    XMaterial material() default XMaterial.OAK_SIGN;

    String name();

    String description();
}
