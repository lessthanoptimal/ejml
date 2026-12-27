/*
 * Copyright (c) 2023, Peter Abeles. All Rights Reserved.
 *
 * This file is part of Efficient Java Matrix Library (EJML).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.ejml.dense.row.decomposition.eig;

import org.ejml.UtilEjml;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.NormOps_DDRM;
import org.ejml.interfaces.decomposition.EigenDecomposition_F64;
import org.junit.jupiter.api.Test;

import static org.ejml.dense.row.decomposition.CheckDecompositionInterface_DDRM.safeDecomposition;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestWatchedDoubleStepQRDecomposition_DDRM extends GeneralEigenDecompositionCheck_DDRM {
    @Override
    public EigenDecomposition_F64<DMatrixRMaj> createDecomposition() {
        return new WatchedDoubleStepQRDecomposition_DDRM(computeVectors);
    }

    @Test
    @Override
    public void allTests() {
        super.allTests();
        super.justEigenValues();
    }

    @Test void repeatedRealEigenvalues() {
        computeVectors = true;
        // Issue #200. Each occurrence of 1 has a different column above it.
        checkRepeated(new double[][]{{0.2, 0.3, 0.5}, {0, 1, 0}, {0, 0, 1}}, 3);
        checkRepeated(new double[][]{{1, 2, 4}, {0, 0, 0}, {0, 0, 0}}, 3);
        // The two occurrences of 1 are separated by a different eigenvalue.
        checkRepeated(new double[][]{{1, 1, 1}, {0, 2, 1}, {0, 0, 1}}, 3);
        checkRepeated(new double[][]{{3, 2, 1, 3}, {0, 1, 1, 1}, {0, 0, 2, 1}, {0, 0, 0, 1}}, 4);
        // A complex conjugate pair before the repeated real eigenvalue.
        checkRepeated(new double[][]{{0, -1, 1, 2}, {1, 0, 3, 5}, {0, 0, 2, 0}, {0, 0, 0, 2}}, 2);
    }

    private void checkRepeated( double[][] data, int realCount ) {
        var A = new DMatrixRMaj(data);
        var alg = createDecomposition();
        assertTrue(safeDecomposition(alg, A));
        performStandardTests(alg, A, realCount);
    }

    @Test void defectiveEigenvalue() {
        computeVectors = true;
        var alg = createDecomposition();
        // A Jordan block has only one independent eigenvector.
        for (var A : new DMatrixRMaj[]{
                new DMatrixRMaj(new double[][]{{1, 1}, {0, 1}}),
                new DMatrixRMaj(new double[][]{{0, UtilEjml.EPS}, {0, 0}})}) {
            assertTrue(safeDecomposition(alg, A));
            for (int i = 0; i < 2; i++) {
                var v = alg.getEigenVector(i);
                assertEquals(1, NormOps_DDRM.normF(v), UtilEjml.TEST_F64);
                assertEquals(0, v.get(1), UtilEjml.TEST_F64);
            }
        }
    }

    @Test void tinyRealEigenvalue() {
        computeVectors = true;
        var alg = createDecomposition();
        assertTrue(alg.decompose(new DMatrixRMaj(new double[][]{{Double.MIN_VALUE}})));
        assertEquals(1, NormOps_DDRM.normF(alg.getEigenVector(0)), UtilEjml.TEST_F64);
    }
}
