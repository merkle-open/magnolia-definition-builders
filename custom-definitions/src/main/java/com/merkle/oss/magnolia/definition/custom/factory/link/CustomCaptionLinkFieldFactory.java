package com.merkle.oss.magnolia.definition.custom.factory.link;

import info.magnolia.i18nsystem.I18nizer;
import info.magnolia.jcr.util.NodeTypes;
import info.magnolia.objectfactory.ComponentProvider;
import info.magnolia.ui.chooser.Chooser;
import info.magnolia.ui.contentapp.JcrItemDescriber;
import info.magnolia.ui.datasource.jcr.JcrDatasource;
import info.magnolia.ui.datasource.jcr.JcrDatasourceDefinition;
import info.magnolia.ui.dialog.DialogDefinitionRegistry;
import info.magnolia.ui.field.JcrSelectFieldSupport;
import info.magnolia.ui.field.LinkFieldDefinition;
import info.magnolia.ui.field.factory.LinkFieldFactory;

import java.util.Optional;

import javax.jcr.Node;

import com.machinezoo.noexception.Exceptions;
import com.merkle.oss.magnolia.powernode.PowerNode;
import com.merkle.oss.magnolia.powernode.PowerNodeService;
import com.vaadin.ui.ItemCaptionGenerator;

import jakarta.inject.Inject;

public abstract class CustomCaptionLinkFieldFactory extends LinkFieldFactory<Node, LinkFieldDefinition<Node>> {
	protected CustomCaptionLinkFieldFactory(
		final LinkFieldDefinition<Node> definition,
		final ComponentProvider componentProvider,
		final DialogDefinitionRegistry dialogDefinitionRegistry,
		final I18nizer i18nizer,
		final Chooser.Context<Node> context,
		final CustomCaptionSelectFieldSupport.CaptionProvider captionProvider
	) {
		super(definition, componentProvider, componentProvider.newInstance(CustomCaptionSelectFieldSupport.class, captionProvider), dialogDefinitionRegistry, i18nizer, context);
	}

	public static class CustomCaptionSelectFieldSupport extends JcrSelectFieldSupport {
		private final PowerNodeService powerNodeService;
		private final CaptionProvider captionProvider;

		@Inject
		public CustomCaptionSelectFieldSupport(
			final JcrDatasourceDefinition datasourceDefinition,
			final JcrDatasource datasource,
			final JcrItemDescriber jcrItemDescriber,
			final PowerNodeService powerNodeService,
			final CaptionProvider captionProvider
		) {
			super(datasourceDefinition, datasource, jcrItemDescriber);
			this.powerNodeService = powerNodeService;
			this.captionProvider = captionProvider;
		}

		@Override
		public ItemCaptionGenerator<Node> getItemCaptionGenerator() {
			return node -> Optional.ofNullable(node)
				.filter(n -> !Exceptions.wrap().get(() -> n.isNodeType(NodeTypes.Deleted.NAME)))
				.map(powerNodeService::convertToPowerNode)
				.flatMap(captionProvider::get)
				.orElseGet(() -> super.getItemCaptionGenerator().apply(node));
		}

		public interface CaptionProvider {
			Optional<String> get(PowerNode node);
		}
	}
}
