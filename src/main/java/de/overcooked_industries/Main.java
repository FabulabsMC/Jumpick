import de.overcooked_industries.jar.JarProcessor;
import de.overcooked_industries.visitors.ConstantFindingClassVisitor;


void main() throws IOException {
    JarProcessor.processMinecraftJar("26.3", (name) -> name.endsWith(".class"), ConstantFindingClassVisitor::new, true);
}