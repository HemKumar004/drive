import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class SecretRecoverManual {

    public static void main(String[] args) throws IOException {
        // Read the JSON from file
        BufferedReader reader = new BufferedReader(new FileReader("input.json"));
        StringBuilder jsonBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            jsonBuilder.append(line.trim());
        }
        reader.close();
        String json = jsonBuilder.toString();

        // Process each test case
        if (json.contains("\"testcase1\"")) {
            String tc1 = extractBlock(json, "testcase1");
            BigInteger secret1 = recoverSecret(tc1);
            System.out.println("✅ Test Case 1 Secret: " + secret1);
        }
        if (json.contains("\"testcase2\"")) {
            String tc2 = extractBlock(json, "testcase2");
            BigInteger secret2 = recoverSecret(tc2);
            System.out.println("✅ Test Case 2 Secret: " + secret2);
        }
    }

    // Recover secret from a single JSON block
    static BigInteger recoverSecret(String json) {
        int n = extractIntFromBlock(json, "n");
        int k = extractIntFromBlock(json, "k");

        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            String key = String.valueOf(i);
            if (!json.contains("\"" + key + "\"")) continue;

            int base = extractIntFromBlock(json, key, "base");
            String value = extractStringFromBlock(json, key, "value");

            BigInteger x = BigInteger.valueOf(i);
            BigInteger y = manualBaseToDecimal(value, base);

            xList.add(x);
            yList.add(y);

            if (xList.size() == k) break; // Only need k points
        }

        // Manual Lagrange interpolation to find a₀
        BigInteger secret = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            BigInteger xi = xList.get(i);
            BigInteger yi = yList.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = xList.get(j);
                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger li = numerator.divide(denominator);
            BigInteger term = yi.multiply(li);
            secret = secret.add(term);
        }

        return secret;
    }

    // Manual integer extraction from JSON (strips quotes)
    static int extractIntFromBlock(String json, String key) {
        String search = "\"" + key + "\"";
        int index = json.indexOf(search);
        if (index == -1) return -1;

        int colon = json.indexOf(":", index);
        int comma = json.indexOf(",", colon);
        int endBrace = json.indexOf("}", colon);
        int end = (comma != -1 && comma < endBrace) ? comma : endBrace;

        String numStr = json.substring(colon + 1, end).trim();

        // Remove quotes if present
        if (numStr.startsWith("\"") && numStr.endsWith("\"")) {
            numStr = numStr.substring(1, numStr.length() - 1);
        }

        return Integer.parseInt(numStr);
    }

    // Extract integer inside a nested key, e.g., "1" -> "base"
    static int extractIntFromBlock(String json, String blockKey, String intKey) {
        String search = "\"" + blockKey + "\"";
        int index = json.indexOf(search);
        int nextBrace = json.indexOf("{", index);
        int closeBrace = findMatchingBrace(json, nextBrace);

        String block = json.substring(nextBrace, closeBrace + 1);
        return extractIntFromBlock(block, intKey); // now strips quotes
    }

    // Extract string inside a nested key, e.g., "1" -> "value"
    static String extractStringFromBlock(String json, String blockKey, String strKey) {
        String search = "\"" + blockKey + "\"";
        int index = json.indexOf(search);
        int nextBrace = json.indexOf("{", index);
        int closeBrace = findMatchingBrace(json, nextBrace);

        String block = json.substring(nextBrace, closeBrace + 1);

        String searchStr = "\"" + strKey + "\"";
        int keyIndex = block.indexOf(searchStr);
        int colon = block.indexOf(":", keyIndex);
        int quoteStart = block.indexOf("\"", colon);
        int quoteEnd = block.indexOf("\"", quoteStart + 1);

        return block.substring(quoteStart + 1, quoteEnd);
    }

    // Find matching closing brace
    static int findMatchingBrace(String json, int start) {
        int count = 0;
        for (int i = start; i < json.length(); i++) {
            if (json.charAt(i) == '{') count++;
            else if (json.charAt(i) == '}') count--;
            if (count == 0) return i;
        }
        return -1;
    }

    // Extract block like "testcase1" or "testcase2"
    static String extractBlock(String json, String blockName) {
        int start = json.indexOf("\"" + blockName + "\"");
        int brace = json.indexOf("{", start);
        int end = findMatchingBrace(json, brace);
        return json.substring(brace, end + 1);
    }

    // Manual base-N to decimal conversion
    static BigInteger manualBaseToDecimal(String value, int base) {
        BigInteger result = BigInteger.ZERO;
        BigInteger baseBI = BigInteger.valueOf(base);

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int digit = charToInt(c);
            result = result.multiply(baseBI).add(BigInteger.valueOf(digit));
        }
        return result;
    }

    // Convert character to digit
    static int charToInt(char c) {
        if (Character.isDigit(c)) return c - '0';
        return 10 + (Character.toLowerCase(c) - 'a');
    }
}
