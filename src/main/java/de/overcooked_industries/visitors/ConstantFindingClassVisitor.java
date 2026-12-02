package de.overcooked_industries.visitors;

import de.overcooked_industries.util.EqualityBitflags;
import de.overcooked_industries.util.UnpickUtil;
import org.objectweb.asm.*;

import static de.overcooked_industries.jar.JarProcessor.outputText;
import static de.overcooked_industries.jar.JarProcessor.seen;

public class ConstantFindingClassVisitor extends ClassVisitor {
    private final Object lookOutFor = 3600000.0F;
    // See EqualityBitflags
    private final int matchingFlags = EqualityBitflags.MATCH_WHOLE_NUMBERS_THAT_ARE_MULTIPLES_OF_NUMBER_SEARCHED_FOR.flag | EqualityBitflags.MATCH_WHOLE_NUMBERS_DIVISIBLE_BY_NUMBER_SEARCHED_FOR.flag;
    private final String className;

    /**
     * Constructs a new {@link ConstantFindingClassVisitor}.
     *
     * @param api the ASM API version implemented by this visitor. Must be one of the {@code
     *            ASM}<i>x</i> values in {@link Opcodes}.
     */
    public ConstantFindingClassVisitor(int api, String name) {
        super(api);
        this.className = name;
        seen.clear();
    }

    @Override
    public MethodVisitor visitMethod(final int access, final String methodName, final String descriptor, final String signature, final String[] exceptions) {
        return new ConstantFindingMethodVisitor(api, className, methodName, descriptor, lookOutFor, matchingFlags);
    }

    @Override
    public FieldVisitor visitField(final int access, final String fieldName, final String descriptor, final String signature, final Object value) {
        if(!EqualityBitflags.searchForFields(matchingFlags)) return null;

        boolean equal = UnpickUtil.checkUnpickablesEqualityWithFlags(lookOutFor, value, matchingFlags);
        if (equal && !seen.contains(className + fieldName + descriptor)) {
            outputText.append(UnpickUtil.toUnpickScope("", className, fieldName, descriptor));
            seen.add(className + fieldName + descriptor);
        }

        return null;
    }
}
