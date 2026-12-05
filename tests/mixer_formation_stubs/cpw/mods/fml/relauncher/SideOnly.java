package cpw.mods.fml.relauncher;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target({ElementType.METHOD,ElementType.TYPE,ElementType.FIELD})
public @interface SideOnly { Side value(); }
