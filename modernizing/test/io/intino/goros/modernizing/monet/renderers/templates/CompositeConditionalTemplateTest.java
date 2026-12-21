package io.intino.goros.modernizing.monet.renderers.templates;

import io.intino.itrules.FrameBuilder;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CompositeConditionalTemplateTest {
	@Test
	public void rendersTheConditionalCompositeToggleInsteadOfTheStaticHeading() {
		FrameBuilder frame = new FrameBuilder("compositeView");
		frame.add("conditional");
		frame.add("definition", "Beneficiario");
		frame.add("name", "discapacidad");
		frame.add("label", "Tiene calificación de discapacidad");
		frame.add("show", new FrameBuilder("show", "fields").add("field", new FrameBuilder("field", "select").add("name", "tipologiaDiscapacidad").add("label", "Tipología")));

		String result = new io.intino.goros.modernizing.monet.renderers.templates.konos.FormDefinitionTemplate().render(frame.toFrame());

		assertTrue(result.contains("Switch(title=\"Tiene calificación de discapacidad\", format=airBottom) enabled as Action Readonly"));
		assertTrue(result.contains("Block conditionalContent"));
		assertTrue(result.contains("Block content as Relative(width=90%)"));
		assertFalse(result.contains("Block content\n    Block content"));
		assertFalse(result.contains("Text(format=h5 airBottom"));
	}

	@Test
	public void persistsAndRestoresTheConditionalStateInTheGeneratedTemplate() {
		FrameBuilder frame = new FrameBuilder("compositeView", "conditional");
		frame.add("package", "com.example");
		frame.add("module", "services");
		frame.add("boxName", "Services");
		frame.add("definition", "Beneficiario");
		frame.add("name", "discapacidad");
		FrameBuilder field = new FrameBuilder("field", "select");
		field.add("code", "tipologia_discapacidad");
		field.add("name", "tipologiaDiscapacidad");
		frame.add("show", new FrameBuilder("show", "fields", "composite", "conditional").add("field", field));

		String result = new io.intino.goros.modernizing.monet.renderers.templates.java.FormDefinitionTemplate().render(frame.toFrame());

		assertTrue(result.contains("field.setEnabled(e.state() == io.intino.alexandria.ui.displays.events.actionable.ToggleEvent.State.On)"));
		assertTrue(result.contains("boolean compositeEnabled = field.isEnabled();"));
		assertTrue(result.contains("conditionalContent.visible(compositeEnabled);"));
		assertTrue(result.contains("tipologiaDiscapacidad.onSelect"));
		assertTrue(result.contains("tipologiaDiscapacidad.selection"));
	}
}
