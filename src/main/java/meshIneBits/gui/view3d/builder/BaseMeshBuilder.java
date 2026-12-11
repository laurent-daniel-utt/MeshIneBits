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

package meshIneBits.gui.view3d.builder;

import meshIneBits.*;
import meshIneBits.config.CraftConfig;
import meshIneBits.gui.view3d.Visualization3DConfig;
import meshIneBits.scheduler.AScheduler;
import meshIneBits.scheduler.AdvancedScheduler;
import meshIneBits.util.CustomLogger;
import meshIneBits.util.Vector3;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PShape;

import java.util.*;

import static meshIneBits.config.CraftConfig.nbBitsBatch;
import static meshIneBits.gui.view3d.view.BaseVisualization3DView.WindowStatus;

public class BaseMeshBuilder implements IMeshShapeBuilder {

  public static final CustomLogger logger = new CustomLogger(BaseMeshBuilder.class);
  private final PApplet context;
  private final Mesh mesh;

  private int num=0;
//private Vector<Strip> layerstrips=new Vector<>();
private  ArrayList<ArrayList<Strip>> meshstrips=new ArrayList<>();
  public BaseMeshBuilder(PApplet context, Mesh mesh) {
    this.context = context;
    this.mesh = mesh;
  }

  @Override
  public PavedMeshBuilderResult buildMeshShape() {
    //TODO mesh has to be scheduled before build the shape of mesh.
    if (!mesh.isPaved()) {
      return new PavedMeshBuilderResult(null, null);
    }
    Vector<BitShape> bitShapes = new Vector<>();
    PShape meshShape = context.createShape(PConstants.GROUP);
    mesh.getLayers().forEach((layer) -> {
      //TODO temporary code, need to be clean after!!!
      List<Bit3D> bitsInCurrentLayer = AScheduler.getSetBit3DsSortedFrom(
              mesh.getScheduler().filterBits(layer.sortBits()));
      int layerId = layer.getLayerNumber();
      bitsInCurrentLayer.forEach(bit3D -> {
        BitShape bitShape = buildBitShape((NewBit3D) bit3D);
        updateBitShapeLocation(bit3D, bitShape);
        bitShape.setLayerId(layerId);
        NewBit2D newBit2D = ((NewBit3D) bit3D).getBaseBit();
        Vector<SubBit2D> validSubBits = newBit2D.getValidSubBits();
        for (int i = 0; i < validSubBits.size(); i++) {
          int batchId = ((AdvancedScheduler) mesh.getScheduler()).getSubBitBatch(
                  validSubBits.get(i));
          if (batchId != -1) {
            bitShape.getSubBitShapes()
                    .get(i)
                    .setLayerId(layerId)
                    .setBatchId(batchId);
          }
        }

        meshShape.addChild(bitShape.getShape());
        bitShapes.add(bitShape);
      });
    });
    return new PavedMeshBuilderResult(meshShape, bitShapes);
  }

  private void updateBitShapeLocation(Bit3D bit3D, BitShape bitShape) {
    bitShape.rotateZ((float) bit3D.getOrientation().getEquivalentAngleRad());
//    bitShape.getShape().rotate(bit3D.getOrientation().get);
    bitShape.setBit(bit3D);
    bitShape.translate(
        (float) bit3D.getOrigin().x,
        (float) bit3D.getOrigin().y,
        (float) bit3D.getLowerAltitude());
  }

  BitShape buildBitShape(Bit3D bit3D) {
    /*Modify method to build shape of bit here (ie: extrude from area ...*/
    BitShape shapeBit = BitShape.create(context);
    bit3D.getRawAreas().forEach(area -> {
      PShape subBit = ExtrusionFromAreaService.getInstance()
          .buildShapeFromArea(context, area, Visualization3DConfig.BIT_THICKNESS);
      shapeBit.addChild(subBit);
    });
    shapeBit.getShape().setFill(Visualization3DConfig.MESH_COLOR.getRGB());

    return shapeBit;
  }

  @SuppressWarnings("unused")
  BitShape buildBitShape(NewBit3D bit3D) {
    /*Modify method to build shape of bit here (ie: extrude from area ...*/
    BitShape shapeBit = BitShape.create(context);
    bit3D.getBaseBit().getValidSubBits().forEach(subBit2D -> {
      PShape shape = ExtrusionFromAreaService.getInstance()
          .buildShapeFromArea(context, subBit2D.getAreaCB(), Visualization3DConfig.BIT_THICKNESS);
      SubBitShape subBitShape = new SubBitShape(shape);
      shapeBit.addSubBit(subBitShape, subBit2D);
    });
    shapeBit.getShape().setFill(Visualization3DConfig.MESH_COLOR.getRGB());
   if(WindowStatus==2){
    shapeBit.getShape().setStrokeWeight(1f);
   }else{
     shapeBit.getShape().setStrokeWeight(0.3f);
   }
    return shapeBit;
  }

  /**
   * the method that creates Stripes.
   * we iterate through the whole mesh, Layer per Layer,we place the first Stripe of a Layer on the bit which has
   * the extremist point to left,then we see what bits can fit in this stripe and we put them in,then we move on to the next Stripe
   * of the layer(again this new Stripe starts with the extremist bit to left from remaining bits of the layer), and so on until
   * each bit of te layer has been added to a Stripe, once a Layer is done we move to the next Layer and so on until every single
   * bit of the mesh is added to a stripe.
   * @return List of Stripes per Layer(each case is a list of stripes in a Layer)
   * example:meshstrips[3]==>List of Stripes of the 4th Layer
   */

  public ArrayList<ArrayList<Strip>> build_strips(){
    if(!meshstrips.isEmpty())meshstrips.clear();
    if (!mesh.isPaved()) {
      return null;
    }
    mesh.getLayers().forEach((layer) -> {
      List<Bit3D> bitsInCurrentLayer = AScheduler.getSetBit3DsSortedFrom(
              mesh.getScheduler().filterBits(layer.sortBits()));
      ArrayList<Strip> layerstrips=new ArrayList<>();
      HashSet<Bit3D> toremove=new HashSet<>();
      /**we sort bits by the extremist point to left*/
      Collections.sort(bitsInCurrentLayer,Comparator.comparing(Bit3D::getMinX));
      /**while we still have bits in the layer that were not added to a stripe*/
      while(bitsInCurrentLayer.size()>0){
        /** loop to find the extremist bit to left,when creating a new stripe we need to find the extremist bit to left(of the
         remaining bits in the current layer)so we start the stripe at this bit */
        TreeSet<Bit3D>tofindfirstbit=new TreeSet<>(Comparator.comparing(Bit3D::getMinX ));
        for (Bit3D bit:bitsInCurrentLayer){
          tofindfirstbit.add(bit);
        }
        /**creating a new Stripe at its first bit*/
        Iterator<Bit3D>itfirst=tofindfirstbit.iterator();
        layerstrips.add(  new Strip ((NewBit3D)itfirst.next(),layer));
        /**loop through bits of the current layer*/
        for(Bit3D bit3D:bitsInCurrentLayer){
          /**we verify if the bit can fit in the current stripe if not we create a new stripe*/
          if(bit3D.getTwoExtremeXPointsCS().get(0).x>=layerstrips.get(layerstrips.size()-1).getXposition()&&
                  bit3D.getTwoExtremeXPointsCS().get(1).x<=layerstrips.get(layerstrips.size()-1).getXposition()
                          + CraftConfig.workingWidth && num< nbBitsBatch)
          {
            layerstrips.get(layerstrips.size()-1).addBit3D((NewBit3D) bit3D);
            /**we stock the added bits so we can remove them later from the layer so we dont add the same bits multiple times*/
            toremove.add(bit3D);
            /**we increment the number of added bits*/
            num++;
          }
        }
        /**if the number of added bits=number of bits per batch ==>batch is over so we need to reload the deposing machine so
         we need to create a new Stripe even if only 1 bit is remaining in the layer*/
        if(num== nbBitsBatch) {
          num=0;
        }
        layerstrips.get(layerstrips.size()-1).getBits().sort(Comparator.comparing(Bit3D::getMinX));
        /**removing added bits*/
        bitsInCurrentLayer.removeAll(toremove);
      }
      meshstrips.add(layerstrips);
    });
    return meshstrips;
  }





}
