package de.overcooked_industries.util;

///Contains flags to or together as inputs to [UnpickUtil#unpickableObjectsExactlyEqual(java.lang.Object, java.lang.Object)], or-ed together
public enum ConstantFindingFlags {
    //Placeholder so you don't have to write zero ;)
    NONE(0),

    USE_CONTAINS_FOR_STRING_MATCHING(1),
    MATCH_WHOLE_NUMBERS_DIVISIBLE_BY_NUMBER_SEARCHED_FOR(2),
    MATCH_WHOLE_NUMBERS_THAT_ARE_FACTORS_OF_NUMBER_SEARCHED_FOR(4),
    SEARCH_FOR_FIELDS(8),
    MATCH_INCREMENT_INSNS(16);


    public final int flag;
    ConstantFindingFlags(int flag) {
        this.flag = flag;
    }

    public static boolean containsForStringMatching(int flags) {
        return hasProperty(flags, USE_CONTAINS_FOR_STRING_MATCHING);
    }

    public static boolean matchWholeNumbersDivisibleByNumberSearchedFor(int flags) {
        return hasProperty(flags, MATCH_WHOLE_NUMBERS_DIVISIBLE_BY_NUMBER_SEARCHED_FOR);
    }

    public static boolean matchWholeNumbersThatAreFactorsOfNumberSearchedFor(int flags) {
        return hasProperty(flags, MATCH_WHOLE_NUMBERS_THAT_ARE_FACTORS_OF_NUMBER_SEARCHED_FOR);
    }

    public static boolean matchIncrementInstructions(int flags) {
        return hasProperty(flags, MATCH_INCREMENT_INSNS);
    }

    public static boolean searchForFields(int flags) {
        return hasProperty(flags, SEARCH_FOR_FIELDS);
    }

    public static boolean hasProperty(int flags, ConstantFindingFlags property) {
        return (flags & property.flag) > 0;
    }
}