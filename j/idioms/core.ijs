NB. Small executable seed examples; not a puzzle solution.
NB. All these examples use numeric vectors.
sumVector =: +/
prefixSum =: +/\
meanVector =: +/ % #
positiveMask =: 0&<
positiveCount =: +/ @ positiveMask
windowSum =: +/\

NB. Keep tests inside an explicit verb so assert. is a control word.
testCore =: 3 : 0
  assert. 15 -: sumVector 1 2 3 4 5
  assert. 1 3 6 10 15 -: prefixSum 1 2 3 4 5
  assert. 3 = meanVector 1 2 3 4 5
  assert. 0 1 0 1 -: positiveMask _1 2 0 3
  assert. 2 -: positiveCount _1 2 0 3
  assert. 6 9 12 -: 3 windowSum 1 2 3 4 5
  1
)
