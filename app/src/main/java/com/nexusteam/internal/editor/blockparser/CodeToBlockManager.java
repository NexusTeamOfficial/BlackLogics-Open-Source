package com.nexusteam.internal.editor.blockparser;

import android.content.Context;

import com.nexusteam.internal.beans.BlockBean;
import com.nexusteam.internal.editor.blockparser.engine.JavaAstBlockEngine;
import com.nexusteam.internal.editor.blockparser.engine.JavaAstBlockEngine.EngineResult;
import com.nexusteam.internal.editor.blockparser.model.BlockDefinition;
import com.nexusteam.internal.editor.blockparser.result.BlockConversionResult;
import com.nexusteam.internal.editor.blockparser.utils.BlockDefinitionRegistry;
import com.nexusteam.internal.editor.blockparser.utils.BlockParserHelper;
import com.nexusteam.internal.editor.blockparser.utils.KqOpcodeSource;

import java.util.ArrayList;
import java.util.List;

public final class CodeToBlockManager {

    private static EngineResult lastEngineResult;

    private CodeToBlockManager() {
    }

    public static void init(Context context) {
        try {
            KqOpcodeSource.init(context);
        } catch (Throwable t) {
        }
    }

    public static int getKqOpcodeCount() {
        try {
            return KqOpcodeSource.size();
        } catch (Throwable t) {
            return 0;
        }
    }

    public static List convertToBlockBeans(String javaCode) {
        try {
            // Run engine first so variables + better AST matching are available
            convert(javaCode);
        } catch (Throwable ignore) {}
        try {
            return CodeToBlockIntegrator.convertCodeToBlockBeans(javaCode);
        } catch (Throwable t) {
            return new ArrayList();
        }
    }

    public static BlockConversionResult convert(String javaCode) {
        try {
            JavaAstBlockEngine engine = new JavaAstBlockEngine();
            lastEngineResult = engine.convert(javaCode);
            if (lastEngineResult != null
                    && lastEngineResult.conversion != null
                    && lastEngineResult.conversion.isSuccessful()
                    && lastEngineResult.conversion.getTotalBlocksGenerated() > 0) {
                return lastEngineResult.conversion;
            }
        } catch (Throwable t) {
            lastEngineResult = null;
        }
        try {
            return BlockParserHelper.convert(javaCode);
        } catch (Throwable t) {
            return BlockConversionResult.failed(
                    t.getMessage() != null ? t.getMessage() : "convert failed");
        }
    }

    public static EngineResult getLastEngineResult() {
        return lastEngineResult;
    }

    public static List getLastVariables() {
        if (lastEngineResult != null && lastEngineResult.variables != null) {
            return lastEngineResult.variables;
        }
        return new ArrayList();
    }

    public static BlockBean createSourceBlock(String code) {
        try {
            return CodeToBlockIntegrator.createSourceBlockBean(code);
        } catch (Throwable t) {
            return new BlockBean();
        }
    }

    public static void registerCustomBlock(BlockDefinition definition) {
        BlockDefinitionRegistry.getInstance().registerCustom(definition);
    }

    public static void registerCustomBlock(String opcode, String name, String category, String codePattern) {
        BlockDefinition def = new BlockDefinition(opcode, name, category);
        def.setCustom(true);
        def.addCodePattern(codePattern);
        registerCustomBlock(def);
    }

    public static int getRegisteredCount() {
        return BlockDefinitionRegistry.getInstance().getTotalCount();
    }

    public static List getAllRegisteredBlocks() {
        return BlockDefinitionRegistry.getInstance().getAllBlocks();
    }

    public static void clearCustomBlocks() {
        BlockDefinitionRegistry.getInstance().clearCustomBlocks();
    }

    public static String debug(String javaCode) {
        return BlockParserHelper.prettyPrint(BlockParserHelper.convert(javaCode));
    }
}
