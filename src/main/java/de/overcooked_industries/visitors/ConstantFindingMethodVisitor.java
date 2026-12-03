package de.overcooked_industries.visitors;

import de.overcooked_industries.util.ConstantFindingFlags;
import de.overcooked_industries.util.UnpickUtil;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.function.BiFunction;

import static de.overcooked_industries.jar.JarProcessor.outputText;
import static de.overcooked_industries.jar.JarProcessor.seen;
import static de.overcooked_industries.util.UnpickUtil.checkUnpickablesEqualityWithFlags;
import static de.overcooked_industries.util.UnpickUtil.formatingStringContains;

//Some false positives due to arrays also loading numbers,
//TODO: fix the false positives
public class ConstantFindingMethodVisitor extends MethodVisitor {
    final Object lookOutFor;
    final int matchingFlags;
    final String className;
    final String methodName;
    final String descriptor;

    protected ConstantFindingMethodVisitor(int api, String className, String methodName, String descriptor, Object lookOutFor, int matchingFlags) {
        super(api);
        this.lookOutFor = lookOutFor;
        this.matchingFlags = matchingFlags;
        this.className = className;
        this.methodName = methodName;
        this.descriptor = descriptor;
    }

    @Override
    public void visitLdcInsn(Object value) {
        addToOutputIfValid(lookOutFor, value, (lookOutFor, constant) -> checkUnpickablesEqualityWithFlags(lookOutFor, constant, matchingFlags), "@scope ");
    }

    //Useful for chars/ints/bytes/shorts, as SIPUSH or BIPUSH may be used instead of LDC for these types
    @Override
    public void visitIntInsn(final int opcode, final int operand) {
        //We need to do checks for every single one of these because reasons
        if (!(lookOutFor instanceof Integer || lookOutFor instanceof Character || lookOutFor instanceof Byte || lookOutFor instanceof Short))
            return;

        if (!(opcode == Opcodes.SIPUSH || opcode == Opcodes.BIPUSH)) return;

        //This is always widening or identity, so it's fine
        int lOFValue = lookOutFor instanceof Character character ? (int) character : (int) lookOutFor;
        if (lOFValue != operand) return;

        addToOutputIfValid(lOFValue, operand, UnpickUtil::unpickableObjectsExactlyEqual, "@scope ");
    }


    /*
     *     Useful for chars, ints, bytes
     *     Currently responds to:
     *     ICONST_M1, ICONST_0, ICONST_1, ICONST_2, ICONST_3, ICONST_4, ICONST_5,
     *     LCONST_0, LCONST_1, FCONST_0, FCONST_1, FCONST_2, DCONST_0, DCONST_1
     *     TODO: Also target negation and adding for actual inference
     */
    @Override
    public void visitInsn(final int opcode) {
        Number constant = UnpickUtil.toNumber(opcode);
        if (UnpickUtil.toNumber(opcode) != null)
            addToOutputIfValid(lookOutFor, constant, (lookOutFor, c) -> checkUnpickablesEqualityWithFlags(lookOutFor, c, matchingFlags), "@scope ");
    }


    //Useful for String concatenation

    @Override
    public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object... bootstrapMethodArguments) {
        //TODO: Don't blindly trust we get given the right method handle (Should be right though, lol)
        boolean isConstantConcat = "makeConcatWithConstants".equals(name);
        boolean isRegularConcat = "makeConcat".equals(name);
        boolean isStringDotStringConcat = "(Ljava/lang/String;)Ljava/lang/String;".equals(descriptor);
        String lOFF = lookOutFor instanceof String s ? s : (lookOutFor instanceof Integer integer ? Character.toString(((char) (int) integer)) : lookOutFor instanceof Character character ? Character.toString(character) : null);
        if (!(isConstantConcat || isRegularConcat || isStringDotStringConcat)) return;


        BiFunction<Object, Object, Boolean> verifier = (lOF, constant) -> UnpickUtil.checkUnpickablesEqualityWithFlags(lOF, constant, matchingFlags) || formatingStringContains(String.valueOf(constant), lOFF);

        for (Object methodArgument : bootstrapMethodArguments) {
            if (methodArgument instanceof String string && addToOutputIfValid(lookOutFor, string, verifier, "+"))
                return;
        }
    }

    public void visitIincInsn(final int varIndex, final int increment) {
        //we don't really care about what (represented by varIndex) is being incremented, maybe that's a later kind of thing
        if(!ConstantFindingFlags.matchIncrementInstructions(matchingFlags)) return;
        addToOutputIfValid(lookOutFor, increment, (lookOutFor, c) -> checkUnpickablesEqualityWithFlags(lookOutFor, c, matchingFlags), "@scope ");
    }

    //Helper methods

    boolean addToOutputIfValid(Object lookOutFor, Object constant, BiFunction<Object, Object, Boolean> equalityCheck, String prefix) {
        boolean equal = equalityCheck.apply(lookOutFor, constant);
        if (equal && !seen.contains(className + methodName + descriptor)) {
            outputText.append(prefix).append(UnpickUtil.toUnpickScope("method", className, methodName, descriptor));
            seen.add(className + methodName + descriptor);
        }

        return equal;
    }
}
