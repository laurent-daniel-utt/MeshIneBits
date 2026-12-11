/*------------------------------------------------------------------------------
 -  MeshIneBits is a Java software to disintegrate a 3d mesh (model in .stl)
 -  into a network of standard parts (called "Bits").
 -
 -  Copyright (C) 2015-2026 DANIEL Laurent.
 -  Copyright (C) 2015 Cédric Siourakhan
 -  Copyright (C) 2016 Gabriel Magny
 -  Copyright (C) 2016  CASSARD Thibault & GOUJU Nicolas.
 -  Copyright (C) 2017-2018  TRAN Quoc Nhat Han.
 -  Copyright (C) 2018 VALLON Benjamin.
 -  Copyright (C) 2018 LORIMER Campbell.
 -  Copyright (C) 2018 D'AUTUME Christian.
 -  Copyright (C) 2019 DURINGER Nathan (Tests).
 -  Copyright (C) 2020-2021 CLAIRIS Etienne & RUSSO André.
 -  Copyright (C) 2020-2021 DO Quang Bao.
 -  Copyright (C) 2021 VANNIYASINGAM Mithulan.
 -  Copyright (C) 2021  Quang Long
 -  Copyright (C) 2022 Mhamad Atlab
 -  Copyright (C) 2022 Majed Hlaihel
 -  Copyright (C) 2026 Aymeric Sirejol
 -  Copyright (C) 2026 Hugo BENOIT
 -
 -  This program is free software: you can redistribute it and/or modify
 -  it under the terms of the GNU General Public License as published by
 -  the Free Software Foundation, either version 3 of the License, or
 -  (at your option) any later version.
 -
 -  This program is distributed in the hope that it will be useful,
 -  but WITHOUT ANY WARRANTY; without even the implied warranty of
 -  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 -  GNU General Public License for more details.
 -
 -  You should have received a copy of the GNU General Public License
 -  along with this program. If not, see <https://www.gnu.org/licenses/>.
 -----------------------------------------------------------------------------*/

package meshIneBits.gui.view3d.view;

import controlP5.*;
import meshIneBits.gui.view3d.util.animation.AnimationIndexIncreasedListener;
import meshIneBits.util.Logger;
import processing.core.PFont;

import java.util.ArrayList;
import java.util.Arrays;

import static meshIneBits.gui.view3d.oldversion.GraphicElementLabel.*;

public class UIPWAnimation extends UIParameterPanel implements
    AnimationIndexIncreasedListener {

  private Button exportAll;
  public static Button Animation;
  private Button export;
  private Toggle toggleSubBit;
  private Toggle toggleBits;
  private Toggle toggleBatch;
  private Toggle toggleLayers;
  private Toggle toggleCurrent;
  private Toggle toggleFull;
  private Slider sliderAnimation;
  private Button speedUpButton;
  private Button speedDownButton;

  private Button next;
  private Button previous;
  private Button pauseButton;

  private boolean pausing = false;
  private boolean animating = false;

  private final ArrayList<Tooltip> tooltipsToShow = new ArrayList<>();

  public UIPWAnimation(processing.core.PApplet parent, ControlP5 control, UIPWListener listener,
      float originX, float originY, float panelWidth, float panelHeight) {
    super(parent, control, listener, originX, originY, panelWidth, panelHeight);
  }

  @Override
  public void onOpen() {
    animating = false;
    pausing = false;
    if (Animation != null) {
      Animation.getCaptionLabel().setText(ANIMATION);
    }
    if (pauseButton != null) {
      pauseButton.getCaptionLabel().setText(PAUSE);
    }
    syncProcessorFromToggles();
  }

  /**
   * ControlP5 toggles are initialized visually (e.g. LAYER/FULL) without firing
   * {@link #controlEvent}; push the selected options to the processor after each panel rebuild.
   */
  public void syncProcessorFromToggles() {
    UIPWListener listener = getListener();
    if (listener == null) {
      return;
    }
    if (toggleLayers != null && toggleLayers.getState()) {
      listener.onActionListener(this, BY_LAYER, true);
    } else if (toggleBatch != null && toggleBatch.getState()) {
      listener.onActionListener(this, BY_BATCH, true);
    } else if (toggleBits != null && toggleBits.getState()) {
      listener.onActionListener(this, BY_BIT, true);
    } else if (toggleSubBit != null && toggleSubBit.getState()) {
      listener.onActionListener(this, BY_SUB_BIT, true);
    }
    if (toggleFull != null && toggleFull.getState()) {
      listener.onActionListener(this, FULL, true);
    } else if (toggleCurrent != null && toggleCurrent.getState()) {
      listener.onActionListener(this, ONE_BY_ONE, true);
    }
  }

  @Override
  public void onClose() {
  }

  @Override
  protected void generateButton() {
    int color = 255;
    PFont font = createFont("arial bold", 15);
    Animation = getControl().addButton(ANIMATION)
        .setSize(140, 30)
        .setColorLabel(255)
        .setFont(font);
    export = getControl().addButton(EXPORT)
        .setSize(140, 30)
        .setColorLabel(255)
        .setFont(font);
    exportAll = getControl().addButton(EXPORTAll)
        .setSize(140, 30)
        .setColorLabel(255)
        .setFont(font);
    toggleSubBit = getControl().addToggle(BY_SUB_BIT)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(BY_SUB_BIT)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleLayers.setState(false);
            toggleBatch.setState(false);
            toggleBits.setState(false);
          }
        });

    toggleBits = getControl().addToggle(BY_BIT)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(BY_BIT)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleLayers.setState(false);
            toggleBatch.setState(false);
            toggleSubBit.setState(false);
          }
        });

    toggleBatch = getControl().addToggle(BY_BATCH)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(BY_BATCH)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleLayers.setState(false);
            toggleBits.setState(false);
            toggleSubBit.setState(false);
          }
        });

    toggleLayers = getControl().addToggle(BY_LAYER)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(BY_LAYER)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleBits.setState(false);
            toggleBatch.setState(false);
            toggleSubBit.setState(false);
          }
        });
    toggleLayers.setState(true);

    toggleCurrent = getControl().addToggle(ONE_BY_ONE)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(ONE_BY_ONE)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleFull.setState(false);
          }
        })
        .setState(false);
    toggleFull = getControl().addToggle(FULL)
        .setSize(20, 20)
        .setColorBackground(color(255, 250))
        .setColorActive(color)
        .setColorForeground(color + 50)
        .setLabel(FULL)
        .setFont(font)
        .onClick((e) -> {
          if (e.getController()
              .getValue() == 1.0) {
            toggleCurrent.setState(false);
          }
        })
        .setState(true);

    sliderAnimation = getControl().addSlider(ANIMATION_SLICER);
    sliderAnimation.setVisible(true)
        .setSize(200, 30)
        .getCaptionLabel()
        .setFont(font);

    speedUpButton = getControl().addButton(SPEED_UP)
        .setVisible(true)
        .setSize(30, 30)
        .setColorLabel(255)
        .setFont(font);
    speedUpButton.getCaptionLabel()
        .setText(">>");
    speedDownButton = getControl().addButton(SPEED_DOWN)
        .setVisible(true)
        .setSize(30, 30)
        .setColorLabel(255)
        .setFont(font);
    speedDownButton.getCaptionLabel()
        .setText("<<");

    next = getControl().addButton(NEXT)
        .setVisible(true)
        .setSize(30, 30)
        .setColorLabel(255)
        .setFont(font);
    next.getCaptionLabel()
        .setText(">");

    previous = getControl().addButton(PREVIOUS)
        .setVisible(true)
        .setSize(30, 30)
        .setColorLabel(255)
        .setFont(font);
    previous.getCaptionLabel()
        .setText("<");

    pauseButton = getControl().addButton(PAUSE)
        .setVisible(true)
        .setSize(50, 30)
        .setColorLabel(255);
    pauseButton.getCaptionLabel()
        .setText(PAUSE)
        .setFont(font);

    PFont tooltipFont = createFont("arial bold", 10);

    Textarea exportTooltipTextare = getControl()
        .addTextarea("tooltipExport")
        .setText("Export to OBJ")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    exportTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea exportAllTooltipTextare = getControl()
        .addTextarea("tooltipExportAll")
        .setText("Export All from chosen option to OBJ")
        .setSize(52, 80)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    exportAllTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea SpeedUpTooltipTextare = getControl()
        .addTextarea("tooltSpeedUp")
        .setText("Speed up")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    SpeedUpTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea SpeedDownTooltipTextare = getControl()
        .addTextarea("tooltSpeeddown")
        .setText("Speed down")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    SpeedDownTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea NextStepTooltipTextare = getControl()
        .addTextarea("tooltNext")
        .setText("Next")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    NextStepTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea PreviousStepTooltipTextare = getControl()
        .addTextarea("tooltPrevious")
        .setText("Previous")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    PreviousStepTooltipTextare.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea bitTooltipTextarea = getControl()
        .addTextarea("tooltipBits")
        .setText("Animation/Export by Bits")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    bitTooltipTextarea.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea batchTooltipTextarea = getControl()
        .addTextarea("tooltipBatch")
        .setText("Animation/Export by Batch")
        .setSize(145, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    batchTooltipTextarea.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea layerTooltipTextarea = getControl().addTextarea("tooltipLayers")
        .setText("Animation/Export by Layers")
        .setSize(150, 18)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    layerTooltipTextarea.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea currentTooltipTextarea = getControl().addTextarea("tooltipCurrent")
        .setText("Animation/Export \n one by one")
        .setSize(145, 36)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    currentTooltipTextarea.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    Textarea fullTooltipTextarea = getControl().addTextarea("tooltipFull")
        .setText("Animation/Export \n the evolution")
        .setSize(145, 36)
        .setColorBackground(color(220))
        .setColor(color(50)).setFont(tooltipFont).setLineHeight(12).hide()
        .hideScrollbar();
    fullTooltipTextarea.getValueLabel()
        .getStyle()
        .setMargin(1, 0, 0, 5);

    disableTooltipPointer(
        exportTooltipTextare, exportAllTooltipTextare, SpeedUpTooltipTextare,
        SpeedDownTooltipTextare, NextStepTooltipTextare, PreviousStepTooltipTextare,
        bitTooltipTextarea, batchTooltipTextarea, layerTooltipTextarea,
        currentTooltipTextarea, fullTooltipTextarea);

    Tooltip<Textarea, Toggle> batchTooltip = new Tooltip<>(batchTooltipTextarea, toggleBatch);
    Tooltip<Textarea, Toggle> bitTooltip = new Tooltip<>(bitTooltipTextarea, toggleBits);
    Tooltip<Textarea, Toggle> layerTooltip = new Tooltip<>(layerTooltipTextarea, toggleLayers);
    Tooltip<Textarea, Toggle> currentTooltip = new Tooltip<>(currentTooltipTextarea, toggleCurrent);
    Tooltip<Textarea, Toggle> fullTooltip = new Tooltip<>(fullTooltipTextarea, toggleFull);
    Tooltip<Textarea, Button> exportTooltip = new Tooltip<>(exportTooltipTextare, export);
    Tooltip<Textarea, Button> SpeedUpTooltip = new Tooltip<>(SpeedUpTooltipTextare, speedUpButton);
    Tooltip<Textarea, Button> SpeedDownTooltip = new Tooltip<>(SpeedDownTooltipTextare, speedDownButton);
    Tooltip<Textarea, Button> NextTooltip = new Tooltip<>(NextStepTooltipTextare, next);
    Tooltip<Textarea, Button> PreviousTooltip = new Tooltip<>(PreviousStepTooltipTextare, previous);
    Tooltip<Textarea, Button> exportAllTooltip = new Tooltip<>(exportAllTooltipTextare, exportAll);

    tooltipsToShow.addAll(
        Arrays.asList(batchTooltip, bitTooltip, layerTooltip, currentTooltip, fullTooltip,
            exportTooltip, SpeedUpTooltip, SpeedDownTooltip, NextTooltip, PreviousTooltip,
            exportAllTooltip));

    initComponentPosition();
  }

  @Override
  protected void updateButton() {
    displayTooltips();
  }

  private void initComponentPosition() {
    int btnW = panelSizeW(0.55f);
    int sliderW = panelSizeW(0.82f);
    int smallBtn = panelSizeW(0.12f);

    Animation.setPosition(px(0.09f), py(0.20f)).setSize(btnW, 30);
    export.setPosition(px(0.09f), py(0.55f)).setSize(btnW, 30);
    exportAll.setPosition(px(0.5f), py(0.55f)).setSize(btnW, 30);
    sliderAnimation.setPosition(px(0.09f), py(0.47f)).setSize(sliderW, 30);

    toggleSubBit.setPosition(px(0.09f), py(0.25f)).setSize(20, 20);
    toggleBits.setPosition(px(0.09f), py(0.3f)).setSize(20, 20);
    toggleBatch.setPosition(px(0.09f), py(0.35f)).setSize(20, 20);
    toggleLayers.setPosition(px(0.09f), py(0.4f)).setSize(20, 20);
    toggleCurrent.setPosition(px(0.7f), py(0.3f)).setSize(20, 20);
    toggleFull.setPosition(px(0.7f), py(0.4f)).setSize(20, 20);
    speedDownButton.setPosition(px(0.09f), py(0.51f)).setSize(smallBtn, 30);
    speedUpButton.setPosition(px(0.45f), py(0.51f)).setSize(smallBtn, 30);
    previous.setPosition(px(0.6f), py(0.51f)).setSize(smallBtn, 30);
    next.setPosition(px(0.75f), py(0.51f)).setSize(smallBtn, 30);
    pauseButton.setPosition(px(0.24f), py(0.51f)).setSize(panelSizeW(0.2f), 30);
    for (Tooltip tooltip : tooltipsToShow) {
      float[] position = tooltip.positionOfComponent();
      float[] size = tooltip.sizeOfComponent();
      float tooltipX = clampLocalX(position[0] + size[0], tooltip.getTooltipText().getWidth());
      tooltip.setTooltipPosition(new float[]{tooltipX, position[1]});
    }
  }

  @Override
  protected void relayout() {
    initComponentPosition();
  }

  private void disableTooltipPointer(Textarea... tooltips) {
    for (Textarea tooltip : tooltips) {
      tooltip.setMousePressed(false);
    }
  }

  private void displayTooltips() {
    hideTooltip();
    Tooltip tooltipToShow = getTooltipsEnteredMouse();
    if (tooltipToShow != null) {
      tooltipToShow.showTooltip(true);
    }
  }

  public Tooltip getTooltipsEnteredMouse() {
    if ((pmouseX() - mouseX()) == 0 && (pmouseY() - mouseY()) == 0) {
      for (Tooltip tooltip : tooltipsToShow) {
        boolean isFocused = tooltip.mouseEntered(mouseX(), mouseY());
        if (isFocused) {
          return tooltip;
        }
      }
    }
    return null;
  }

  private void hideTooltip() {
    tooltipsToShow.forEach((tooltip -> {
      if (tooltip.getTooltipText().isVisible()) {
        tooltip.showTooltip(false);
      }
    }));
  }

  @Override
  public void controlEvent(ControlEvent theEvent) {
    switch (theEvent.getName()) {
      case BY_SUB_BIT:
      case BY_BIT:
      case BY_BATCH:
      case BY_LAYER:
      case FULL:
      case ONE_BY_ONE:
        if (theEvent.getValue() == 1.0) {
          if (getListener() != null) {
            getListener().onActionListener(this, theEvent.getName(),
                (float) 1.0 == theEvent.getValue());
          }
        }
        break;
      case PAUSE:
        pausing = !pausing;
        if (pausing) {
          pauseButton.getCaptionLabel().setText(PLAY);
        } else {
          pauseButton.getCaptionLabel().setText(PAUSE);
        }
        if (getListener() != null) {
          getListener().onActionListener(this, theEvent.getName(), theEvent.getValue());
        }
        break;

      case ANIMATION:
        //Prevent the By Batch animation from starting if the mesh is not scheduled
        if(toggleBatch.getState() && !BaseVisualization3DView.isMeshScheduled()){
          Logger.message("The mesh must be scheduled before starting By Batch animation");
          break;
        }
        if (Animation.getCaptionLabel().getText().equals(STOP)) {
          pauseButton.getCaptionLabel().setText(PAUSE);
        }
        pausing = false;

        animating = !animating;
        updateComponent();
        if (getListener() != null) {
          getListener().onActionListener(this, theEvent.getName(), theEvent.getValue());
        }
        break;
      case ANIMATION_SLICER:
        if (pausing && getListener() != null) {
          getListener().onActionListener(this, theEvent.getName(), theEvent.getValue());
        }
        break;
      case NEXT:
      case PREVIOUS:
      case EXPORTAll:
      case EXPORT:
      case SPEED_DOWN:
      case SPEED_UP:
        if (getListener() != null) {
          getListener().onActionListener(this, theEvent.getName(), theEvent.getValue());
        }
        break;
      default:
        break;
    }
  }

  private void updateComponent() {
    toggleSubBit.setVisible(!animating);
    toggleBits.setVisible(!animating);
    toggleBatch.setVisible(!animating);
    toggleLayers.setVisible(!animating);
    toggleFull.setVisible(!animating);
    toggleCurrent.setVisible(!animating);
  }

  @Override
  public void updateIndexRange(int min, int max) {
    if (sliderAnimation != null) {
      sliderAnimation.setRange(min, max);
    }
  }

  @Override
  @SuppressWarnings("all")
  public void onIndexChangeListener(int index) {
    if (sliderAnimation != null) {
      try {
        sliderAnimation.setValue(index);
      } catch (NoClassDefFoundError ignored) {
        logger.logERRORMessage(ignored.getMessage());
      }
    }
  }

  public boolean isCurrentToggled(){
    return toggleCurrent.getState();
  }

  public boolean isFullToggled(){
    return toggleFull.getState();
  }

  public boolean isBatchToggled(){
    return toggleBatch.getState();
  }
}
