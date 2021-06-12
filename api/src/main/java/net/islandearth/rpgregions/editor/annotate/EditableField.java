package net.islandearth.rpgregions.editor.annotate;

import net.islandearth.rpgregions.utils.XMaterial;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @deprecated in favour of {@link net.islandearth.rpgregions.gui.GuiEditable}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Deprecated
public @interface EditableField {

    XMaterial material() default XMaterial.OAK_SIGN;

    String name();

    String description();
}
