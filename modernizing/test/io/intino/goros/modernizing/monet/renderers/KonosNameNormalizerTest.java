package io.intino.goros.modernizing.monet.renderers;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class KonosNameNormalizerTest {
	@Test
	public void namesOnlyAnonymousComponentsWithShortStableNames() {
		String source = "Template Main\n"
				+ "    Block(layout=Vertical)\n"
				+ "        Text(value=\"Title\")\n"
				+ "        Link(title=\"Open\") open as Action\n"
				+ "        Block > TemplateStamp(template=Child) child\n";

		String expected = "Template Main\n"
				+ "    Block(layout=Vertical) a1\n"
				+ "        Text(value=\"Title\") a2\n"
				+ "        Link(title=\"Open\") open as Action\n"
				+ "        Block a3 > TemplateStamp(template=Child) child\n";

		assertEquals(expected, KonosNameNormalizer.normalize(source));
	}
}
