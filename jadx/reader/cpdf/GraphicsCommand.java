package com.cerience.reader.cpdf;

import java.util.Stack;

/* JADX INFO: loaded from: classes.dex */
class GraphicsCommand {
    private String cmd;
    private Stack<Object> operands = new Stack<>();

    GraphicsCommand() {
    }

    String getOperation() {
        return this.cmd;
    }

    Object getPrevOperand() {
        if (this.operands.empty()) {
            return null;
        }
        return this.operands.pop();
    }

    void setOperation(String operation) {
        this.cmd = operation;
    }

    void addOperand(Object operand) {
        this.operands.push(operand);
    }
}
