package CPU;

public class ALU {

    private ControlUnit controlUnit;

    public ALU(ControlUnit controlUnit) {
        this.controlUnit = controlUnit;
    }

    public void setControlUnit(ControlUnit controlUnit) {
        this.controlUnit = controlUnit;
    }

    public int operate(Register input1, Register input2, Instruction opcode) {
        int val1 = Integer.parseInt(input1.getIntegerValueAsString());
        int val2 = Integer.parseInt(input2.getIntegerValueAsString());
        switch (opcode) {
            case ADD:
                return applyResultAndFlags(val1 + val2);
            case SUB:
                return applyResultAndFlags(val1 - val2);
            default:
                return 0;
        }
    }

    private int applyResultAndFlags(int rawOutput) {
        boolean oFlag = rawOutput > 127 || rawOutput < -128;
        int wrapped = (byte) rawOutput;
        boolean zFlag = (wrapped == 0);
        boolean nFlag = (wrapped < 0);
        this.controlUnit.setFlags(oFlag, zFlag, nFlag);
        return wrapped;
    }
}
