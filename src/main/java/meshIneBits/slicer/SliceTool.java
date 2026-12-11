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

package meshIneBits.slicer;

import java.util.Observable;
import java.util.Vector;
import meshIneBits.Mesh;
import meshIneBits.MeshEvents;
import meshIneBits.Model;
import meshIneBits.config.CraftConfig;
import meshIneBits.util.Logger;
import meshIneBits.util.Segment2D;
import meshIneBits.util.Triangle;
import meshIneBits.util.Vector3;

/**
 * The slice tool slices the model into slices, it does so by going trough all model triangles and
 * slice those into 2D lines. <br>
 * <img src="./doc-files/slices.png" alt=""> <br>
 * For each slice, it go through all the triangles of the model. If the z of the slice is between
 * the z_min and the z_max of the triangle, then it call the method {@link
 * Triangle#project2D(double)}, which returns a {@link Segment2D} (class representing in a plane
 * since it admits only Coordinates in x and y). Each segment is then recorded in the {@link Slice}
 * object. At the end of {@link #sliceModel()} we get a collection of slices composed of segments
 * that form the outline of the mesh.
 */
public class SliceTool extends Observable implements Runnable {

  private Model model;
  private Vector<Slice> slices = new Vector<>();

  /**
   * SliceTool register itself to a {@link Mesh}, which is updated when the slicing is finished.
   *
   * @param mesh {@link Mesh} that will collect the slices when slicing is finished.
   */
  public SliceTool(Mesh mesh) {
    addObserver(mesh);
    this.model = mesh.getModel();
  }

  /**
   * Used on a dummy version of the mesh to test if object is manifold before importing
   * the model to the real mesh.
   *
   * Doesn't register as a listener to avoid view updating. This is meant to be
   * a fully background task.
   *
   * @param mesh {@link Mesh} that will collect the slices when slicing is finished.
   */
  public SliceTool(Mesh mesh, boolean dummy) {
    this.model = mesh.getModel();
  }

  /**
   * @return {@link Vector} of {@link Slice}
   */
  public Vector<Slice> getSlices() {
    return slices;
  }

  /**
   * Slicing algorithm. One slice per layer, and each slice stays right at the middle of layer
   */
  @Override
  public void run() {
    Logger.updateStatus("Slicing mesh");
    Vector3 modelMax = model.getMax();
    double sliceDistance = CraftConfig.bitThickness + CraftConfig.layersOffset;
    double firstSliceHeight =
        CraftConfig.firstSliceHeightPercent / 100 * CraftConfig.bitThickness; // right at the middle
    int sliceCount = (int) (Math.floor((modelMax.z - firstSliceHeight) / sliceDistance) + 1);

    for (int i = 0; i < sliceCount; i++) {
      Slice s = new Slice();
      s.setAltitude(firstSliceHeight + i * sliceDistance);
      slices.add(s); // holder
    }

    int n = 0;
    int totalProgress = model.getTriangles()
        .size() + sliceCount;
    for (Triangle t : model.getTriangles()) {
      Logger.setProgress(++n, totalProgress);

      // Finding zMin between 3 vertices
      double zMin = t.point[0].z;
      if (t.point[1].z < zMin) {
        zMin = t.point[1].z;
      }
      if (t.point[2].z < zMin) {
        zMin = t.point[2].z;
      }

      // Finding zMax between 3 vertices
      double zMax = t.point[0].z;
      if (t.point[1].z > zMax) {
        zMax = t.point[1].z;
      }
      if (t.point[2].z > zMax) {
        zMax = t.point[2].z;
      }

      // Project each segment on slices
      int inf = (int) Math.floor(
          (zMin - firstSliceHeight) / sliceDistance); // index of lowest floor above zMin
      int sup = (int) Math.floor(
          (zMax - firstSliceHeight) / sliceDistance); // index of highest floor under zMax
      for (int i = Math.max(inf, 0); i <= Math.min(sup, sliceCount - 1); i++) {
        Slice s = slices.get(i);
        double sliceZ = s.getAltitude();
        Segment2D project2D = t.project2D(sliceZ);
        if (project2D != null) {
          s.addModelSegment(project2D);
        }
      }
    }

    Logger.updateStatus("Optimizing slices");
    for (int i = 0; i < sliceCount; i++) {
      Logger.setProgress(++n, totalProgress);
      //Optimize slices and test
      if(!slices.get(i).optimize()){
        throw new RuntimeException("Object non manifold");
      };
    }

    Logger.updateStatus("Mesh sliced");
    setChanged();
    notifyObservers(MeshEvents.SLICED);
  }

  /**
   * Start the slicing in a thread.
   */
  public void sliceModel() {
//        Thread t = new Thread(this);
//        t.start();
    this.run();
  }
}
