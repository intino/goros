package io.intino.goros.modernizing.monet.renderers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gives generated Konos controls a compact, stable name when the template did
 * not provide one. Konos otherwise derives a name from its source position;
 * those positional names become very long nested Java class names.
 */
final class KonosNameNormalizer {
	private static final Set<String> COMPONENTS = new HashSet<>(Arrays.asList(
			"AvatarIconButton", "Block", "Button", "Date", "Dialog", "File", "Heading", "Icon", "Image",
			"InheritTemplateStamp", "Item", "Link", "List", "Map", "MaterialIconButton", "MaterialIconToggle",
			"Number", "SearchBox", "Selector", "SplitButton", "Spinner", "Switch", "Table", "Template",
			"TemplateStamp", "Text", "Toolbar"
	));

	private KonosNameNormalizer() {
	}

	static String normalize(String source) {
		AtomicInteger counter = new AtomicInteger();
		String[] lines = source.split("\\n", -1);
		for (int i = 0; i < lines.length; i++) lines[i] = nameAnonymousComponent(lines[i], counter);
		return String.join("\n", lines);
	}

	private static String nameAnonymousComponent(String line, AtomicInteger counter) {
		int indentationEnd = 0;
		while (indentationEnd < line.length() && Character.isWhitespace(line.charAt(indentationEnd))) indentationEnd++;
		int typeEnd = indentationEnd;
		while (typeEnd < line.length() && Character.isLetterOrDigit(line.charAt(typeEnd))) typeEnd++;
		String type = line.substring(indentationEnd, typeEnd);
		if (!COMPONENTS.contains(type)) return line;

		int declarationEnd = typeEnd;
		if (declarationEnd < line.length() && line.charAt(declarationEnd) == '(') declarationEnd = closingParenthesis(line, declarationEnd);
		if (declarationEnd < 0) return line;
		String tail = line.substring(declarationEnd).trim();
		if (!tail.isEmpty() && !tail.startsWith("as ") && !tail.startsWith(">")) return line;

		return line.substring(0, declarationEnd) + " a" + counter.incrementAndGet() + line.substring(declarationEnd);
	}

	private static int closingParenthesis(String line, int start) {
		int depth = 0;
		boolean quoted = false;
		for (int i = start; i < line.length(); i++) {
			char current = line.charAt(i);
			if (current == '"' && (i == 0 || line.charAt(i - 1) != '\\')) quoted = !quoted;
			if (quoted) continue;
			if (current == '(') depth++;
			if (current == ')' && --depth == 0) return i + 1;
		}
		return -1;
	}
}
