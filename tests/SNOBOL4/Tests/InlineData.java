// InlineData.java — xUnit's [InlineData(...)]: the arguments of one run of a @Theory, written as strings and
// converted to the method's parameter types (String, int, long, boolean, char, double; "null" is null for a String).
package SNOBOL4.Tests;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @Repeatable(InlineData.List.class)
public @interface InlineData {
    String[] value();
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) @interface List { InlineData[] value(); }
}
