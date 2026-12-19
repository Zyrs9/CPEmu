import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class TextEditorController implements Initializable {

    @FXML
    private TextArea code_TextArea;

    @FXML
    private Button save_btn;

    @FXML
    private Button inspect_btn;

    @FXML
    private Button format_btn;

    @FXML
    private Button load_btn;

    @FXML
    private Button help_btn;

    private FXMLDocumentController mainController;

    public void setMainController(FXMLDocumentController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void drawSavePane(ActionEvent event) {
        Stage st = new Stage();
        FileChooser fileChooser = new FileChooser();
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("TXT files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);
        File file = fileChooser.showSaveDialog(st);

        if (file != null) {
            this.saveFile(this.code_TextArea.getText(), file);
        }
    }

    @FXML
    private void showHelp(ActionEvent event) {
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI("https://github.com/Zyrs9/CPEmu#instruction-set"));
        } catch (IOException | URISyntaxException ex) {
        }
    }

    private void saveFile(String content, File file) {
        try (FileWriter fileWriter = new FileWriter(file)) {
            fileWriter.write(content);
        } catch (IOException ex) {
        }
    }

    @FXML
    public void inspect(ActionEvent event) {
        ArrayList<String> machineCode = assemble();
        if (machineCode == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < machineCode.size(); i++) {
            String addrBin = String.format("%4s", Integer.toBinaryString(i)).replace(' ', '0');
            sb.append(addrBin).append(" (").append(i).append("): ").append(machineCode.get(i)).append('\n');
        }
        Alert al = new Alert(Alert.AlertType.INFORMATION);
        al.setTitle("Assembly Succeeded");
        al.setHeaderText("Compiled " + machineCode.size() + " instruction(s)/word(s)");
        al.setContentText(sb.toString());
        al.showAndWait();
    }

    @FXML
    public void loadIntoRam(ActionEvent event) {
        ArrayList<String> machineCode = assemble();
        if (machineCode == null) {
            return;
        }
        if (this.mainController == null) {
            this.throwErrorAlert("Main emulator window is not attached.");
            return;
        }
        this.mainController.loadAssembledProgram(machineCode);
        Stage stage = (Stage) this.load_btn.getScene().getWindow();
        stage.close();
    }

    private ArrayList<String> assemble() {
        ArrayList<String> code = new ArrayList<>();
        String[] rawLines = this.getCode().split("\\R");
        for (int lineIdx = 0; lineIdx < rawLines.length; lineIdx++) {
            String line = stripCommentsAndNormalize(rawLines[lineIdx]);
            if (line.isEmpty()) {
                continue;
            }
            if (code.size() >= 16) {
                this.throwErrorAlert("Program exceeds 16-byte RAM capacity (max 16 lines).\nLine " + (lineIdx + 1) + ": " + line);
                return null;
            }

            if (line.length() == 8 && isValidBinary(line)) {
                code.add(line);
                continue;
            }

            String[] lineParts = line.split(" ");
            String opcode = lineParts[0];

            if (opcode.equals("ADD") || opcode.equals("SUB")) {
                if (lineParts.length != 2) {
                    this.throwErrorAlert("Syntax error on line " + (lineIdx + 1) + ": " + line);
                    return null;
                }
                String prefix = opcode.equals("ADD") ? "1000" : "1001";
                String[] arguments = lineParts[1].split(",", -1);
                if (arguments.length != 2 || arguments[0].isEmpty() || arguments[1].isEmpty()) {
                    this.throwErrorAlert("Syntax error (expected two operands) on line " + (lineIdx + 1) + ": " + line);
                    return null;
                }
                String op1Bits = parseRegisterOperand(arguments[0], line);
                if (op1Bits == null) {
                    return null;
                }
                String op2Bits = parseRegisterOperand(arguments[1], line);
                if (op2Bits == null) {
                    return null;
                }
                code.add(prefix + op1Bits + op2Bits);
            } else if (isSingleAddressOpcode(opcode)) {
                if (lineParts.length != 2) {
                    this.throwErrorAlert("Syntax error on line " + (lineIdx + 1) + ": " + line);
                    return null;
                }
                String prefix = getSingleAddressPrefix(opcode);
                String addrBits = parseMemoryOperand(lineParts[1], line);
                if (addrBits == null) {
                    return null;
                }
                code.add(prefix + addrBits);
            } else if (opcode.equals("HALT")) {
                if (lineParts.length > 1) {
                    this.throwErrorAlert("Syntax error on line " + (lineIdx + 1) + ": " + line + "\nThe HALT instruction must not take parameters.");
                    return null;
                }
                code.add("11110000");
            } else {
                this.throwErrorAlert("Unknown OPCODE, the instruction is not valid.\nLine " + (lineIdx + 1) + ": " + line);
                return null;
            }
        }

        if (code.isEmpty()) {
            this.throwErrorAlert("No instructions found to assemble.");
            return null;
        }
        return code;
    }

    private String parseRegisterOperand(String operand, String line) {
        if (operand.length() == 1) {
            switch (operand) {
                case "A":
                    return "00";
                case "B":
                    return "01";
                case "C":
                    return "10";
                case "D":
                    return "11";
                default:
                    this.throwErrorAlert("Referencing an invalid register in: " + line);
                    return null;
            }
        }

        char ns = operand.charAt(operand.length() - 1);
        String regSt = operand.substring(0, operand.length() - 1);
        if (regSt.isEmpty()) {
            this.throwErrorAlert("Missing register value before suffix in: " + line);
            return null;
        }

        if (ns == 'B') {
            if (regSt.length() > 2) {
                this.throwErrorAlert("Only 4 registers available (00,01,10,11) binary\nReferencing a register with more than two digits in binary format on line: " + line);
                return null;
            }
            return this.fillZeros(regSt, ns, 2, line);
        } else if (ns == 'D') {
            if (!this.isValidDecimal(regSt)) {
                this.throwErrorAlert("Non-decimal digit found on line: " + line);
                return null;
            }
            if (regSt.length() > 1 || Integer.parseInt(regSt) > 3) {
                this.throwErrorAlert("Only 4 registers available (0,1,2,3) decimal\nReferencing a non-existent register on line: " + line);
                return null;
            }
            return toTwoBitBinary(Integer.parseInt(regSt));
        } else if (ns == 'H') {
            if (!this.isValidHex(regSt)) {
                this.throwErrorAlert("Non-hexadecimal digit found on line: " + line);
                return null;
            }
            if (regSt.length() > 1 || Integer.parseInt(regSt, 16) > 3) {
                this.throwErrorAlert("Only 4 registers available (0,1,2,3) hexadecimal\nReferencing a non-existent register on line: " + line);
                return null;
            }
            return toTwoBitBinary(Integer.parseInt(regSt, 16));
        } else {
            this.throwErrorAlert("Unknown numbering system in: " + line);
            return null;
        }
    }

    private String parseMemoryOperand(String operand, String line) {
        if (operand.length() < 2) {
            this.throwErrorAlert("The suffix identifying the address format is missing or incorrect.\nLine: " + line);
            return null;
        }
        char base = operand.charAt(operand.length() - 1);
        String dirSt = operand.substring(0, operand.length() - 1);
        if (base == 'B') {
            if (dirSt.length() > 4) {
                this.throwErrorAlert("CPEmu Memory Range: (0000-1111) binary\nAttempting to address memory with more than 4 digits in binary format on line: " + line);
                return null;
            }
            return this.fillZeros(dirSt, base, 4, line);
        } else if (base == 'D') {
            if (!this.isValidDecimal(dirSt)) {
                this.throwErrorAlert("Non-decimal digit found on line: " + line);
                return null;
            }
            if (dirSt.length() > 2 || Integer.parseInt(dirSt) > 15) {
                this.throwErrorAlert("CPEmu Memory Range: (0-15) decimal\nAttempting to address memory out of range on line: " + line);
                return null;
            }
            return this.getIntBinaryAsString(Integer.parseInt(dirSt));
        } else if (base == 'H') {
            if (!this.isValidHex(dirSt)) {
                this.throwErrorAlert("Non-hexadecimal digit found on line: " + line);
                return null;
            }
            if (dirSt.length() > 1) {
                this.throwErrorAlert("CPEmu Memory Range: (0-F) hexadecimal\nAttempting to address memory with more than 1 digit in hexadecimal format on line: " + line);
                return null;
            }
            return this.getHexBynaryAsString(dirSt);
        } else {
            this.throwErrorAlert("The suffix identifying the address format is missing or incorrect.\nLine: " + line);
            return null;
        }
    }

    private boolean isSingleAddressOpcode(String opcode) {
        return opcode.equals("JUMP") || opcode.equals("JUMP_NEG") || opcode.equals("JUMP_ZRO")
                || opcode.equals("JUMP_ABV") || opcode.equals("JUMP_OFW")
                || opcode.equals("LOAD_A") || opcode.equals("LOAD_B") || opcode.equals("LOAD_C") || opcode.equals("LOAD_D")
                || opcode.equals("STORE_A") || opcode.equals("STORE_B") || opcode.equals("STORE_C") || opcode.equals("STORE_D");
    }

    private String getSingleAddressPrefix(String opcode) {
        switch (opcode) {
            case "LOAD_D": return "0000";
            case "LOAD_B": return "0001";
            case "LOAD_A": return "0010";
            case "LOAD_C": return "0011";
            case "STORE_A": return "0100";
            case "STORE_B": return "0101";
            case "STORE_C": return "0110";
            case "STORE_D": return "0111";
            case "JUMP": return "1010";
            case "JUMP_NEG": return "1011";
            case "JUMP_ZRO": return "1100";
            case "JUMP_ABV": return "1101";
            case "JUMP_OFW": return "1110";
            default: return "";
        }
    }

    private String toTwoBitBinary(int value) {
        switch (value) {
            case 0: return "00";
            case 1: return "01";
            case 2: return "10";
            case 3: return "11";
            default: return "00";
        }
    }

    private String stripCommentsAndNormalize(String rawLine) {
        String s = rawLine;
        int hashIdx = s.indexOf('#');
        if (hashIdx >= 0) {
            s = s.substring(0, hashIdx);
        }
        int slashIdx = s.indexOf("//");
        if (slashIdx >= 0) {
            s = s.substring(0, slashIdx);
        }
        s = s.trim().toUpperCase();
        s = s.replaceAll("\\s*,\\s*", ",");
        s = s.replaceAll("\\s+", " ");
        return s;
    }

    public String getIntBinaryAsString(int i) {
        return String.format("%4s", Integer.toBinaryString(i & 0x0F)).replace(' ', '0');
    }

    public String getHexBynaryAsString(String hex) {
        return getIntBinaryAsString(Integer.parseInt(hex, 16));
    }

    public String fillZeros(String st, char base, int size, String line) {
        if (base == 'B') {
            if (this.isValidBinary(st)) {
                StringBuilder toReturn = new StringBuilder();
                for (int i = 0; i < size - st.length(); i++) {
                    toReturn.append('0');
                }
                toReturn.append(st);
                return toReturn.toString();
            } else {
                this.throwErrorAlert("Non-binary digit found on line: " + line);
                return null;
            }
        }
        return null;
    }

    public void throwErrorAlert(String error) {
        Alert al = new Alert(Alert.AlertType.ERROR);
        al.setTitle("Error assembling code");
        al.setContentText(error);
        al.showAndWait();
    }

    public boolean isValidBinary(String st) {
        if (st.isEmpty()) {
            return false;
        }
        for (int i = 0; i < st.length(); i++) {
            if (st.charAt(i) != '0' && st.charAt(i) != '1') {
                return false;
            }
        }
        return true;
    }

    public boolean isValidDecimal(String st) {
        if (st.isEmpty()) {
            return false;
        }
        for (int i = 0; i < st.length(); i++) {
            char c = st.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public boolean isValidHex(String st) {
        if (st.isEmpty()) {
            return false;
        }
        for (int i = 0; i < st.length(); i++) {
            char c = st.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return true;
    }

    @FXML
    public void formatCode(ActionEvent event) {
        String[] rawLines = this.code_TextArea.getText().split("\\R", -1);
        StringBuilder formatted = new StringBuilder();
        for (String raw : rawLines) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("#") || trimmed.startsWith("//")) {
                if (formatted.length() > 0) {
                    formatted.append('\n');
                }
                formatted.append(trimmed);
            } else {
                String normalized = stripCommentsAndNormalize(trimmed);
                if (!normalized.isEmpty()) {
                    if (formatted.length() > 0) {
                        formatted.append('\n');
                    }
                    formatted.append(normalized);
                }
            }
        }
        this.code_TextArea.setText(formatted.toString());
    }

    public String getCode() {
        return this.code_TextArea.getText();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
}
