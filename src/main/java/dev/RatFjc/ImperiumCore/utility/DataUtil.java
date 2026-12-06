package dev.RatFjc.ImperiumCore.utility;

import dev.RatFjc.ImperiumCore.extras.pairing.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DataUtil {

    /**
     * Parses a valid Duration from the given text.
     * @param context The text that will be converted into a Duration
     * @return A Duration
     */
    public static Duration parseDuration(String context) {
        final Pattern pattern = Pattern.compile("(\\d+)([smhd])");
        if (context == null) throw new NullPointerException("The input provided cannot be null.");

        context = context.toLowerCase();
        Matcher matcher = pattern.matcher(context);

        Duration duration = Duration.ZERO;
        while (matcher.find()) {
            long amount = Long.parseLong(matcher.group(1));
            String type = matcher.group(2);

            switch (type) {
                case "s" -> duration = duration.plus(Duration.ofSeconds(amount));
                case "m" -> duration = duration.plus(Duration.ofMinutes(amount));
                case "h" -> duration = duration.plus(Duration.ofHours(amount));
                case "d" -> duration = duration.plus(Duration.ofDays(amount));
            }
        }
        return duration;
    }

    /**
     * Parses a double from a string
     * @param value The string
     * @return A valid double. Will return 0 if the parsing fails.
     */
    public static double parseDouble(String value) {
        double result;
        try {
            result = Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            result = 0;
        }
        return result;
    }

    public static int parseInt(String value) {
        int result;
        try {
            result = Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            result = 0;
        }
        return result;
    }

    public static float parseFloat(String value) {
        float result;
        try {
            result = Float.parseFloat(value);
        } catch (NumberFormatException e) {
            result = 0;
        }
        return result;
    }

    /**
     * Converts the string provided into a valid UUID.
     * @param input The string to convert
     * @return A valid UUID, or null if the conversion failed
     */
    public static @Nullable UUID stringToUUID(String input) {
        if (input == null) return null;
        UUID result = null;
        try {
            result = UUID.fromString(input);
        } catch (IllegalArgumentException ignored) {

        }
        return result;
    }

    /**
     * Intended to get a string-integer {@link Pair} with the following expression:
     * <br>
     * <br>
     * {@link String}:{@link Integer}
     * @param input The string to parse
     * @return The resulting {@link Pair}, not null
     * @throws NumberFormatException if the input does not match the required expression, or if the object
     * found is not a valid integer
     * @throws IllegalArgumentException if the input provided is invalid in some way
     * @throws NullPointerException if the input provided is null
     */
    public static @NotNull Pair<String, Integer> parseData(String input) {
        if (input == null) throw new NullPointerException("The input provided is invalid.");
        if (!input.contains(":")) throw new IllegalArgumentException("The input provided is invalid.");
        String[] splits = input.split(":", 2);
        if (splits[1].length() > 4) throw new IllegalArgumentException("The value extracted is too large.");
        if (splits[0].isEmpty()) throw new IllegalArgumentException("The input provided is empty.");
        return new Pair<>(splits[0], Integer.parseInt(splits[1].trim()));
    }

    public static <R> @Nullable R randomElementFromList(List<R> input) {
        Random random = new Random();
        if (input.isEmpty()) return null;
        int index = random.nextInt(input.size());
        return input.get(index);
    }

    public static <P> boolean containsType(List<?> list, Class<P> type) {
        return list.stream()
                .anyMatch(type::isInstance);
    }

    /**
     * Converts an array ([]) to a {@link List}.
     * @param array The array to be converted
     * @return A valid {@link List}, not null
     * @param <R> The type of the elements within the array
     */
    public static <R> List<R> arrayToList(R[] array) {
        return Arrays.asList(array);
    }

    public static <R> List<R> arrayToList(Collection<R> array) {
        return new ArrayList<>(array);
    }

    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map) {
        List<Map.Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());

        Map<K, V> out = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : list) out.put(entry.getKey(), entry.getValue());

        return out;
    }

    /**
     * Returns the element on the specified index within a map.
     * @param map The map to index
     * @param index The index
     * @return An entry, or null if the operation failed
     * @throws IndexOutOfBoundsException if index > {@link Map#size()}
     */
    public static <K, V> Map.@Nullable Entry<K, V> getPosition(Map<K, V> map, int index) {
        if (index > map.size()) throw new IndexOutOfBoundsException();
        for (int i = 0; i < map.size(); i++) {
            if (i == index) {
                List<Map.Entry<K, V>> entryList = new ArrayList<>(map.entrySet());
                return entryList.get(index);
            }
        }
        return null;
    }

    /**
     * Collects an array of pairs and puts them into a {@link Map}
     * @param pairs The pairs to be collected
     * @return A new Map containing all the pairs
     */
    @SafeVarargs
    public static <K, V> Map<K, V> fromPairs(Pair<K, V>... pairs) {
        Map<K, V> out = new HashMap<>();
        for (Pair<K, V> pair : pairs) out.put(pair.key(), pair.value());
        return out;
    }

    public static <K, V> Map.Entry<K, V> getLast(Map<K, V> map) {
        int last = map.size() - 1;
        return getPosition(map, last);
    }

    public static byte[] addToArray(byte[] array, byte element) {
        byte[] result = new byte[array.length + 1];

        System.arraycopy(array, 0, result, 0, array.length);
        result[result.length - 1] = element;
        return result;
    }

    public static byte[] byteArray(Byte... elements) {
        byte[] out = new byte[]{};
        for (byte element : elements) {
            out = addToArray(out, element);
        }
        return out;
    }

    public static byte[] concatenate(byte[]... arrays) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        for (byte[] array : arrays) {
            try {
                stream.write(array);
            } catch (IOException e) {
                LogUtil.log("Something went wrong while to output a byte stream: " + e.getMessage());
            }
        }
        return stream.toByteArray();
    }

    /**
     * Ensures that the file provided is a YAML configuration file.
     * @param file The file to validate
     * @return Whether the file provided is YAML.
     */
    public static boolean validateYaml(File file) {
        String name = file.getName();
        return name.endsWith(".yml") || name.endsWith(".yaml");
    }

    public static double truncate(double input) {
        return new BigDecimal(String.valueOf(input))
                .setScale(2, RoundingMode.DOWN)
                .doubleValue();
    }

    public static <P> boolean equalsAll(P original, P... objects) {
        for (P obj : objects) if (original != obj) return false;
        return true;
    }

    /**
     * Determines whether an object is original, or equal to any other object provided. What exactly determines
     * equality depends on the object's {@link #equals(Object)} implementation.
     * @param original The original object
     * @param objects The objects to compare to the original
     * @return Whether any of the objects provided are equal to the original
     * @param <P> The object type
     */
    public static <P> boolean equalsAny(P original, P... objects) {
        for (P obj : objects) if (original.equals(obj)) return true;
        return false;
    }

    /**
     * The same as {@link #equalsAny(Object, Object[])} but with strings. This implementation is not case-sensitive.
     * @param original The original string
     * @param objects The strings to match against
     * @return Whether the original string is a match with any of the provided values
     */
    public static boolean equalsAny(String original, String... objects) {
        for (String string : objects) if (original.equalsIgnoreCase(string)) return true;
        return false;
    }

    /**
     * Waits if necessary for the future to complete, then returns its result. If there is no result, or the operation
     * is interrupted or fails somehow, a default value is returned. The default value can be null.
     * @param future The future to complete
     * @param def The default value to return if the future fails
     * @return A result, or the default if no result is available
     * @param <C> The result's type
     */
    public static <C> @Nullable C getOrElse(CompletableFuture<C> future, @Nullable C def) {
        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            LogUtil.log("The async task provided could not be completed: " + e);
            return def;
        }
    }

    /**
     * Waits if necessary for the future to complete, then returns its result. If there is no result, or the operation
     * is interrupted or fails somehow, a default value is returned. The default value can be null.
     * @param future The future to complete
     * @param def The default value to return if the future fails
     * @param timeout How long, in seconds the task will wait for a result
     * @return A result, or the default if no result is available
     * @param <C> The result's type
     */
    public static <C> @Nullable C getOrElse(CompletableFuture<C> future, @Nullable C def, long timeout) {
        try {
            return future.get(timeout, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            LogUtil.log("The async task provided could not be completed: " + e);
            return def;
        }
    }
}
