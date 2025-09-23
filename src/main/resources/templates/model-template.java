package ${analysis.packageName};

import java.util.Objects;

public class ${analysis.className} {
        #foreach($field in $fields)
private $field.javaType $field.name;
#end

public ${analysis.className}() {}

public ${analysis.className}(#foreach($field in $fields)$field.javaType $field.name#if($foreach.hasNext), #end#end) {
        #foreach($field in $fields)
        this.$field.name = $field.name;
#end
    }

            #foreach($field in $fields)
public $field.javaType ${field.getterName}() { return $field.name; }
public void ${field.setterName}($field.javaType $field.name) { this.$field.name = $field.name; }
        #end

@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ${analysis.className} that = (${analysis.className}) o;
    return Objects.equals(id, that.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);
}

@Override
public String toString() {
    return "${analysis.className}{" +
#foreach($field in $fields)
    "$field.name=" + $field.name +
#if($foreach.hasNext) ", " +
#else "}" #end
#end
    ;
}
}